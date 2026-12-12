package com.rentcar.domain.rental;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.customer.Customer;
import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.shared.AuditableEntity;
import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.utils.RandomUtil;

/** Represents a reservation for a vehicle rental. */
@Entity
@Table(
        name = "rental_reservation",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_rental_reservation_reservation_number",
                    columnNames = {"reservation_number"})
        },
        check = {
            @CheckConstraint(
                    name = "ck_rental_reservation_end_date",
                    constraint = "rental_end_date >= rental_start_date")
        })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RentalReservation extends AuditableEntity {

    public static final int RESERVATION_NUMBER_LENGTH = 17;
    public static final String RESERVATION_NUMBER_REGEX = "^RES-[A-Z]{4}-[A-Z0-9]{8}";

    @Column(nullable = false, updatable = false, length = RESERVATION_NUMBER_LENGTH)
    private String reservationNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RentalPackage rentalPackage;

    @Column(nullable = false)
    private LocalDate rentalStartDate;

    @Column(nullable = false)
    private LocalDate rentalEndDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReservationStatus status;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false, updatable = false)
    private Customer customer;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private @Nullable RentalContract contract;

    public RentalReservation(
            RentalPackage rentalPackage,
            LocalDate rentalStartDate,
            LocalDate rentalEndDate,
            Customer customer,
            Vehicle vehicle) {
        this.rentalStartDate = validateRentalStartDate(rentalStartDate);
        this.rentalEndDate = validateRentalEndDate(rentalEndDate, this.rentalStartDate);
        this.rentalPackage = validateRentalPackage(rentalPackage);
        this.customer = validateCustomer(customer);
        this.vehicle = validateVehicle(vehicle);
        this.reservationNumber = generateReservationNumber();
        this.status = ReservationStatus.PENDING;
    }

    public UUID getCustomerId() {
        return this.customer.getId();
    }

    public UUID getVehicleId() {
        return this.vehicle.getId();
    }

    public void confirm() {
        transitionTo(ReservationStatus.CONFIRMED);
    }

    public void cancel() {
        DomainAssert.condition(
                this.contract == null,
                RentalReservationErrorCode.CONTRACT_CONFLICT,
                "Cannot cancel a reservation with a signed contract.");

        transitionTo(ReservationStatus.CANCELLED);
    }

    public void complete() {
        DomainAssert.condition(
                this.contract != null,
                RentalReservationErrorCode.CONTRACT_CONFLICT,
                "Cannot complete a reservation without a signed contract.");
        DomainAssert.condition(
                this.contract.getStatus() == ContractStatus.CLOSED,
                RentalReservationErrorCode.INVALID_STATUS,
                "Cannot complete a reservation with an open contract.");

        transitionTo(ReservationStatus.COMPLETED);
    }

    private void transitionTo(ReservationStatus newStatus) {
        DomainAssert.condition(
                ReservationStatusUtil.canTransition(this.status, newStatus),
                RentalReservationErrorCode.INVALID_STATUS,
                String.format("Invalid reservation status transition from %s to %s.", this.status, newStatus));
        this.status = newStatus;
    }

    public RentalContract signContract(MonetaryAmount totalAmount, Instant dateSigned) {
        final String paramName = "Rental contract";
        DomainAssert.condition(
                this.status == ReservationStatus.CONFIRMED,
                RentalReservationErrorCode.INVALID_STATUS,
                paramName + " can only be signed for a confirmed reservation.");
        DomainAssert.condition(
                this.contract == null,
                RentalReservationErrorCode.CONTRACT_CONFLICT,
                paramName + " already has a signed contract.");

        RentalContract newContract = new RentalContract(this, totalAmount, dateSigned);
        this.contract = newContract;

        return newContract;
    }

    private String generateReservationNumber() {
        String part1 = RandomUtil.StringGen.generateAlphaString(4);
        String part2 = RandomUtil.StringGen.generateAlphaNumericString(8);
        return String.format("res-%s-%s", part1, part2).toUpperCase(Locale.ROOT);
    }

    private static RentalPackage validateRentalPackage(RentalPackage rentalPackage) {
        final String paramName = "Rental package";
        DomainAssert.notNull(rentalPackage, RentalReservationErrorCode.INVALID_RENTAL_PACKAGE, paramName, null);

        return rentalPackage;
    }

    private static LocalDate validateRentalStartDate(LocalDate rentalStartDate) {
        final String paramName = "Rental start date";
        DomainAssert.notNull(rentalStartDate, RentalReservationErrorCode.INVALID_RENTAL_START_DATE, paramName, null);

        return rentalStartDate;
    }

    private static LocalDate validateRentalEndDate(LocalDate rentalEndDate, LocalDate rentalStartDate) {
        final String paramName = "Rental end date";
        DomainAssert.notNull(rentalEndDate, RentalReservationErrorCode.INVALID_RENTAL_END_DATE, paramName, null);
        DomainAssert.greaterThanOrEquals(
                rentalEndDate,
                rentalStartDate,
                RentalReservationErrorCode.INVALID_RENTAL_END_DATE,
                paramName,
                String.format("%s cannot be before the rental start date; was: %s.", paramName, rentalEndDate));

        return rentalEndDate;
    }

    private static Customer validateCustomer(Customer customer) {
        final String paramName = "Customer reference";
        DomainAssert.notNull(customer, RentalReservationErrorCode.INVALID_CUSTOMER, paramName, null);

        return customer;
    }

    private static Vehicle validateVehicle(Vehicle vehicle) {
        final String paramName = "Vehicle reference";
        DomainAssert.notNull(vehicle, RentalReservationErrorCode.INVALID_VEHICLE, paramName, null);

        return vehicle;
    }
}
