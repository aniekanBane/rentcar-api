package com.rentcar.domain.inventory;

import java.time.LocalDate;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.AuditableEntity;
import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.exceptions.DomainException;

/** Represents a maintenance record for a {@link Vehicle}. */
@Entity
@Table(
        name = "vehicle_maintenance",
        check = {
            @CheckConstraint(
                    name = "ck_vehicle_maintenance_end_date",
                    constraint = "end_date IS NULL OR end_date >= start_date")
        })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VehicleMaintenance extends AuditableEntity {

    public static final int DESCRIPTION_MAX_LENGTH = 1024;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column
    private @Nullable LocalDate endDate;

    @Column(nullable = false, length = DESCRIPTION_MAX_LENGTH)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicle_id", nullable = false, updatable = false)
    private Vehicle vehicle;

    /**
     * Constructs a new {@link VehicleMaintenance} instance with the specified parameters.
     *
     * @param vehicle the {@link Vehicle} associated with this maintenance record
     * @param startDate the start date of the maintenance
     * @param description a description of the maintenance work performed
     * @throws DomainException if any of the parameters fail validation checks
     */
    VehicleMaintenance(Vehicle vehicle, LocalDate startDate, String description) {
        this.vehicle = validateVehicle(vehicle);
        this.startDate = validateStartDate(startDate);
        this.description = validateDescription(description);
    }

    public void setDescription(String description) {
        this.description = validateDescription(description);
    }

    void setEndDate(LocalDate endDate) {
        final String paramName = "Vehicle maintenance end date";

        DomainAssert.notNull(endDate, VehicleMaintenanceErrorCode.INVALID_END_DATE, paramName, null);
        DomainAssert.greaterThanOrEquals(
                endDate,
                this.startDate,
                VehicleMaintenanceErrorCode.INVALID_END_DATE,
                paramName,
                String.format("%s cannot be before the start date (%s); was: %s", paramName, this.startDate, endDate));

        this.endDate = endDate;
    }

    private static LocalDate validateStartDate(LocalDate startDate) {
        final String paramName = "Vehicle maintenance start date";
        DomainAssert.notNull(startDate, VehicleMaintenanceErrorCode.INVALID_START_DATE, paramName, null);

        return startDate;
    }

    private static Vehicle validateVehicle(Vehicle vehicle) {
        final String paramName = "Vehicle reference";
        DomainAssert.notNull(vehicle, VehicleMaintenanceErrorCode.INVALID_VEHICLE_REFERENCE, paramName, null);

        return vehicle;
    }

    private static String validateDescription(String description) {
        final String paramName = "Vehicle maintenance description";
        var trimmed = description == null ? null : description.trim();

        DomainAssert.notEmpty(trimmed, VehicleMaintenanceErrorCode.INVALID_DESCRIPTION, paramName, null);
        DomainAssert.hasMaxLength(
                trimmed, DESCRIPTION_MAX_LENGTH, VehicleMaintenanceErrorCode.INVALID_DESCRIPTION, paramName, null);

        return trimmed;
    }
}
