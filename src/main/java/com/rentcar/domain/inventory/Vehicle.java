package com.rentcar.domain.inventory;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.AuditableEntity;
import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.exceptions.DomainException;
import com.rentcar.utils.StringUtil;

/** Represents a vehicle. */
@Entity
@Table(
        name = "vehicles",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_vehicles_vin", columnNames = "vin"),
            @UniqueConstraint(name = "uk_vehicles_registration_number", columnNames = "registration_number"),
            @UniqueConstraint(name = "uk_vehicles_parking_location", columnNames = "parking_location")
        },
        indexes = {
            @Index(name = "ix_vehicles_make", columnList = "make"),
            @Index(name = "ix_vehicles_model", columnList = "model"),
            @Index(name = "ix_vehicles_color", columnList = "color"),
        })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Vehicle extends AuditableEntity {

    private static final Pattern VIN_PATTERN = Pattern.compile(VehicleConstraint.VIN_REGEX);

    @Column(nullable = false, length = VehicleConstraint.VIN_LENGTH, updatable = false)
    private String vin;

    @Column(nullable = false, length = VehicleConstraint.REG_NUM_MAX_LENGTH)
    private String registrationNumber;

    @Column(nullable = false, length = VehicleConstraint.MAKE_MAX_LENGTH)
    private String make;

    @Column(nullable = false, length = VehicleConstraint.MODEL_MAX_LENGTH)
    private String model;

    @Column(nullable = false, length = VehicleConstraint.COLOR_MAX_LENGTH)
    private String color;

    @Column(nullable = false)
    private int year;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleCategory category;

    @Column(
            nullable = false,
            precision = MonetaryAmount.PRECISION,
            scale = MonetaryAmount.SCALE,
            check = @CheckConstraint(name = "ck_vehicles_daily_base_rate", constraint = "daily_base_rate > 0"))
    private MonetaryAmount dailyBaseRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status;

    @Column(
            check =
                    @CheckConstraint(
                            name = "ck_vehicles_kilometers_driven",
                            constraint = "kilometers_driven IS NULL OR kilometers_driven >= 0"))
    private @Nullable Double kilometersDriven;

    @Column(
            check =
                    @CheckConstraint(
                            name = "ck_vehicles_remaining_fuel",
                            constraint = "remaining_fuel IS NULL OR remaining_fuel >= 0"))
    private @Nullable Double remainingFuel;

    @Column(length = VehicleConstraint.PARKING_LOCATION_MAX_LENGTH)
    private @Nullable String parkingLocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id")
    private @Nullable Agency agency;

    @Column(length = VehicleImage.LOCATION_MAX_LENGTH)
    private @Nullable String featuredImageLocation;

    @ElementCollection
    @CollectionTable(
            name = "vehicle_image",
            joinColumns = @JoinColumn(name = "vehicle_id", nullable = false),
            uniqueConstraints =
                    @UniqueConstraint(
                            name = "uk_vehicle_image_vehicle_id_location",
                            columnNames = {"vehicle_id", "location"}))
    private List<VehicleImage> images = new ArrayList<>();

    @OneToMany(
            mappedBy = "vehicle",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE},
            fetch = FetchType.LAZY)
    @OrderBy("startDate DESC")
    private List<VehicleMaintenance> maintenanceRecords = new ArrayList<>();

    public Vehicle(
            String vin,
            String registrationNumber,
            String make,
            String model,
            String color,
            int year,
            VehicleCategory category,
            MonetaryAmount dailyBaseRate,
            VehicleStatus status) {
        this.vin = validateVin(vin);
        this.registrationNumber = validateRegistrationNumber(registrationNumber);
        this.make = validateMake(make);
        this.model = validateModel(model);
        this.color = validateColor(color);
        this.year = validateYear(year);
        this.category = validateCategory(category);
        this.dailyBaseRate = validateDailyBaseRate(dailyBaseRate);
        this.status = validateStatus(status);
    }

    public void markAsAvailable() {
        if (this.status == VehicleStatus.AVAILABLE) {
            return;
        }

        throwForInvalidStatusTransition(VehicleStatus.AVAILABLE);
        DomainAssert.condition(
                !hasActiveMaintenanceRecord(),
                VehicleErrorCode.INVALID_STATUS_TRANSITION,
                "Cannot mark vehicle as available while it has an active maintenance record.");

        this.status = VehicleStatus.AVAILABLE;
    }

    public void markAsRented() {
        throwForInvalidStatusTransition(VehicleStatus.RENTED);
        this.status = VehicleStatus.RENTED;
    }

    public void setKilometersDriven(@Nullable Double kilometersDriven) {
        if (kilometersDriven == null) {
            this.kilometersDriven = null;
            return;
        }

        DomainAssert.nonNegative(
                kilometersDriven, VehicleErrorCode.INVALID_KILOMETERS_DRIVEN, "Vehicle kilometers driven", null);

        this.kilometersDriven = kilometersDriven;
    }

    public void setRemainingFuel(@Nullable Double remainingFuel) {
        if (remainingFuel == null) {
            this.remainingFuel = null;
            return;
        }

        DomainAssert.nonNegative(
                remainingFuel, VehicleErrorCode.INVALID_REMAINING_FUEL, "Vehicle remaining fuel", null);

        this.remainingFuel = remainingFuel;
    }

    public void setParkingLocation(@Nullable String parkingLocation) {
        if (StringUtil.isNullOrBlank(parkingLocation)) {
            this.parkingLocation = null;
            return;
        }

        String trimmed = parkingLocation.trim();
        DomainAssert.hasMaxLength(
                trimmed,
                VehicleConstraint.PARKING_LOCATION_MAX_LENGTH,
                VehicleErrorCode.INVALID_PARKING_LOCATION,
                "Vehicle parking location",
                null);

        this.parkingLocation = trimmed;
    }

    public @Nullable UUID getAgencyId() {
        return this.agency != null ? this.agency.getId() : null;
    }

    public void setAgency(@Nullable Agency agency) {
        if (this.agency == agency) {
            return;
        }

        @Nullable Agency previous = this.agency;
        this.agency = agency;

        if (previous != null) {
            previous.removeVehicle(this);
        }

        if (agency != null) {
            agency.addVehicle(this);
        }
    }

    public void setFeaturedImageLocation(String imageLocation) {
        String trimmed = imageLocation == null ? null : imageLocation.trim();
        DomainAssert.notEmpty(trimmed, VehicleImageErrorCode.INVALID_LOCATION, "Vehicle image location", null);

        DomainAssert.condition(
                hasImage(trimmed),
                VehicleErrorCode.IMAGE_NOT_FOUND,
                "The image collection has no image at the specified location.");

        this.featuredImageLocation = trimmed;
    }

    public List<VehicleImage> getImages() {
        return Collections.unmodifiableList(this.images);
    }

    public void addImage(VehicleImage image) {
        DomainAssert.notNull(image, VehicleErrorCode.INVALID_IMAGE, "Vehicle image", null);
        if (hasImage(image.getLocation())) {
            return;
        }

        DomainAssert.condition(
                (this.images.size() + 1) <= VehicleConstraint.IMAGES_MAX_COUNT,
                VehicleErrorCode.IMAGES_LIMIT_EXCEEDED,
                "Vehicle image collection must not exceed " + VehicleConstraint.IMAGES_MAX_COUNT + " items.");

        this.images.add(image);

        if (this.featuredImageLocation == null) {
            this.featuredImageLocation = image.getLocation();
        }
    }

    public void removeImage(String imageLocation) {
        String trimmed = imageLocation == null ? null : imageLocation.trim();
        DomainAssert.notEmpty(trimmed, VehicleImageErrorCode.INVALID_LOCATION, "Vehicle image location", null);

        this.images.removeIf(image -> Objects.equals(image.getLocation(), trimmed));

        if (Objects.equals(this.featuredImageLocation, trimmed)) {
            this.featuredImageLocation =
                    this.images.isEmpty() ? null : this.images.get(0).getLocation();
        }
    }

    public List<VehicleMaintenance> getMaintenanceRecords() {
        return Collections.unmodifiableList(this.maintenanceRecords);
    }

    public VehicleMaintenance startMaintenance(LocalDate startDate, String description) {
        throwForInvalidStatusTransition(VehicleStatus.MAINTENANCE);
        DomainAssert.condition(
                !hasActiveMaintenanceRecord(),
                VehicleErrorCode.MAINTENANCE_RECORD_CONFLICT,
                "The vehicle already has an active maintenance record.");

        var maintenanceRecord = new VehicleMaintenance(this, startDate, description);
        this.maintenanceRecords.add(maintenanceRecord);
        this.status = VehicleStatus.MAINTENANCE;

        return maintenanceRecord;
    }

    public void completeMaintenance(LocalDate endDate) {
        var activeRecord = this.maintenanceRecords.stream()
                .filter(r -> r.getEndDate() == null)
                .findFirst()
                .orElseThrow(() -> new DomainException(
                        VehicleErrorCode.MAINTENANCE_RECORD_NOT_FOUND,
                        "No active maintenance record found for this vehicle."));

        activeRecord.setEndDate(endDate);
        markAsAvailable();
    }

    public void addMaintenanceRecord(LocalDate startDate, String description, LocalDate endDate) {
        var maintenanceRecord = new VehicleMaintenance(this, startDate, description);
        maintenanceRecord.setEndDate(endDate);

        this.maintenanceRecords.add(maintenanceRecord);
    }

    public Optional<VehicleMaintenance> getMaintenanceRecord(UUID maintenanceRecordId) {
        DomainAssert.notNull(
                maintenanceRecordId,
                VehicleErrorCode.INVALID_MAINTENANCE_RECORD_ID,
                "Vehicle maintenance record ID",
                null);

        return getMaintenanceRecords().stream()
                .filter(r -> Objects.equals(r.getId(), maintenanceRecordId))
                .findFirst();
    }

    private boolean hasImage(String imageLocation) {
        return getImages().stream().anyMatch(i -> Objects.equals(i.getLocation(), imageLocation));
    }

    private boolean hasActiveMaintenanceRecord() {
        return getMaintenanceRecords().stream().anyMatch(r -> r.getEndDate() == null);
    }

    private static String validateVin(String vin) {
        final String paramName = "Vehicle VIN";
        String normalized = vin == null ? null : vin.trim().toUpperCase(Locale.ROOT);

        DomainAssert.notEmpty(normalized, VehicleErrorCode.INVALID_VIN, paramName, null);
        DomainAssert.hasExactLength(
                normalized, VehicleConstraint.VIN_LENGTH, VehicleErrorCode.INVALID_VIN, paramName, null);
        DomainAssert.condition(
                VIN_PATTERN.matcher(normalized).matches(),
                VehicleErrorCode.INVALID_VIN,
                paramName + " must be 17 characters and contain only uppercase letters (A-H, J-N, P, R-Z) and digits.");

        return normalized;
    }

    private static String validateRegistrationNumber(String registrationNumber) {
        final String paramName = "Vehicle registration number";
        String normalized =
                registrationNumber == null ? null : registrationNumber.trim().toUpperCase(Locale.ROOT);

        DomainAssert.notEmpty(normalized, VehicleErrorCode.INVALID_REGISTRATION_NUMBER, paramName, null);
        DomainAssert.hasMaxLength(
                normalized,
                VehicleConstraint.REG_NUM_MAX_LENGTH,
                VehicleErrorCode.INVALID_REGISTRATION_NUMBER,
                paramName,
                null);

        return normalized;
    }

    private static String validateMake(String make) {
        final String paramName = "Vehicle make";
        String trimmed = make == null ? null : make.trim();

        DomainAssert.notEmpty(trimmed, VehicleErrorCode.INVALID_MAKE, paramName, null);
        DomainAssert.hasMaxLength(
                trimmed, VehicleConstraint.MAKE_MAX_LENGTH, VehicleErrorCode.INVALID_MAKE, paramName, null);

        return trimmed;
    }

    private static String validateModel(String model) {
        final String paramName = "Vehicle model";
        String trimmed = model == null ? null : model.trim();

        DomainAssert.notEmpty(trimmed, VehicleErrorCode.INVALID_MODEL, paramName, null);
        DomainAssert.hasMaxLength(
                trimmed, VehicleConstraint.MODEL_MAX_LENGTH, VehicleErrorCode.INVALID_MODEL, paramName, null);

        return trimmed;
    }

    private static String validateColor(String color) {
        final String paramName = "Vehicle color";
        String trimmed = color == null ? null : color.trim();

        DomainAssert.notEmpty(trimmed, VehicleErrorCode.INVALID_COLOR, paramName, null);
        DomainAssert.hasMaxLength(
                trimmed, VehicleConstraint.COLOR_MAX_LENGTH, VehicleErrorCode.INVALID_COLOR, paramName, null);

        return trimmed;
    }

    private static int validateYear(int year) {
        final String paramName = "Vehicle year";
        DomainAssert.greaterThanOrEquals(
                year, VehicleConstraint.YEAR_MIN_VALUE, VehicleErrorCode.INVALID_YEAR, paramName, null);

        return year;
    }

    private static VehicleCategory validateCategory(VehicleCategory category) {
        final String paramName = "Vehicle category";
        DomainAssert.notNull(category, VehicleErrorCode.INVALID_CATEGORY, paramName, null);

        return category;
    }

    private static MonetaryAmount validateDailyBaseRate(MonetaryAmount dailyBaseRate) {
        final String paramName = "Vehicle daily base rate";
        DomainAssert.notNull(dailyBaseRate, VehicleErrorCode.INVALID_DAILY_BASE_RATE, paramName, null);
        DomainAssert.positive(dailyBaseRate.value(), VehicleErrorCode.INVALID_DAILY_BASE_RATE, paramName, null);

        return dailyBaseRate;
    }

    private static VehicleStatus validateStatus(VehicleStatus status) {
        final String paramName = "Vehicle status";
        DomainAssert.notNull(status, VehicleErrorCode.INVALID_STATUS, paramName, null);

        return status;
    }

    private void throwForInvalidStatusTransition(VehicleStatus newStatus) {
        DomainAssert.condition(
                VehicleStatusUtil.canTransition(this.status, newStatus),
                VehicleErrorCode.INVALID_STATUS_TRANSITION,
                String.format("Invalid vehicle status transition from %s to %s.", this.status, newStatus));
    }
}
