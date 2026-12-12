package com.rentcar.domain.rental;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.AuditableEntity;
import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.MonetaryAmount;

/** Represents a rental contract for a {@link RentalReservation}. */
@Entity
@Table(name = "rental_contract")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RentalContract extends AuditableEntity {

    @Column(
            nullable = false,
            precision = MonetaryAmount.PRECISION,
            scale = MonetaryAmount.SCALE,
            check = @CheckConstraint(name = "ck_rental_contract_total_amount", constraint = "total_amount >= 0"))
    private MonetaryAmount totalAmount;

    @Column(nullable = false, updatable = false)
    private Instant dateSigned;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;

    @Column
    private @Nullable LocalDate vehicleReturnDate;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "reservation_id", nullable = false, unique = true, updatable = false)
    private RentalReservation reservation;

    @OneToMany(mappedBy = "contract", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RentalPayment> payments = new ArrayList<>();

    RentalContract(RentalReservation reservation, MonetaryAmount totalAmount, Instant dateSigned) {
        this.reservation = validateReservation(reservation);
        this.totalAmount = validateTotalAmount(totalAmount);
        this.dateSigned = validateDateSigned(dateSigned);
        this.status = ContractStatus.ACTIVE;
    }

    public UUID getReservationId() {
        return this.reservation.getId();
    }

    public void setTotalAmount(MonetaryAmount totalAmount) {
        this.throwIfClosed("Total amount cannot be updated for a closed rental contract.");

        MonetaryAmount validated = validateTotalAmount(totalAmount);
        MonetaryAmount committedAmount = getPaymentsSum(s -> s != PaymentStatus.DECLINED);
        DomainAssert.greaterThanOrEquals(
                validated,
                committedAmount,
                RentalContractErrorCode.INVALID_TOTAL_AMOUNT,
                "Rental contract total amount",
                "Total amount cannot be less than the total committed payments.");

        this.totalAmount = validated;
    }

    public RentalPackage getRentalPackage() {
        return this.reservation.getRentalPackage();
    }

    public LocalDate getRentalStartDate() {
        return this.reservation.getRentalStartDate();
    }

    public LocalDate getRentalEndDate() {
        return this.reservation.getRentalEndDate();
    }

    public List<RentalPayment> getPayments() {
        return Collections.unmodifiableList(this.payments);
    }

    public MonetaryAmount getTotalPaid() {
        return getPaymentsSum(s -> s == PaymentStatus.APPROVED);
    }

    public MonetaryAmount getRemainingBalance() {
        return this.totalAmount.subtract(getTotalPaid());
    }

    public boolean isFullyPaid() {
        return getTotalPaid().compareTo(this.totalAmount) >= 0;
    }

    public boolean vehicleReturned() {
        return this.vehicleReturnDate != null;
    }

    public boolean vehicleReturnedLate() {
        return this.vehicleReturnDate != null && this.vehicleReturnDate.isAfter(getRentalEndDate());
    }

    public void recordReturn(LocalDate vehicleReturnDate) {
        this.throwIfClosed("Vehicle return cannot be recorded for a closed rental contract.");
        DomainAssert.condition(
                this.vehicleReturnDate == null,
                RentalContractErrorCode.RETURN_CONFLICT,
                "Vehicle return has already been recorded.");

        this.vehicleReturnDate = validateVehicleReturnDate(vehicleReturnDate, this.reservation.getRentalStartDate());
    }

    public void close() {
        this.throwIfClosed("Rental contract is already closed.");
        DomainAssert.condition(
                vehicleReturned(),
                RentalContractErrorCode.VEHICLE_NOT_RETURNED,
                "Rental contract cannot be closed before the vehicle is returned.");
        DomainAssert.condition(
                isFullyPaid(),
                RentalContractErrorCode.UNPAID_BALANCE,
                "Rental contract cannot be closed until it is fully paid.");

        this.status = ContractStatus.CLOSED;
    }

    public RentalPayment addPayment(MonetaryAmount amount, String transactionReference, Instant paymentDate) {
        final String paramName = "Rental payment";

        this.throwIfClosed(paramName + " cannot be added to a closed rental contract.");

        RentalPayment payment =
                new RentalPayment(this, amount, transactionReference, PaymentStatus.PENDING, paymentDate);

        boolean hasDuplicateTransactionReference = getPayments().stream()
                .anyMatch(p -> p.getTransactionReference().equals(payment.getTransactionReference()));
        DomainAssert.condition(
                !hasDuplicateTransactionReference,
                RentalContractErrorCode.PAYMENT_CONFLICT,
                "Attempted to add the same payment twice with a duplicate transaction reference.");

        var committedAmount = getPaymentsSum(s -> s != PaymentStatus.DECLINED);
        var remainingBalance = this.totalAmount.subtract(committedAmount);
        DomainAssert.lessThanOrEquals(
                amount,
                remainingBalance,
                RentalContractErrorCode.INVALID_PAYMENT,
                paramName,
                paramName + " cannot exceed the remaining payable balance.");

        this.payments.add(payment);

        return payment;
    }

    private MonetaryAmount getPaymentsSum(Predicate<PaymentStatus> statusFilter) {
        MonetaryAmount total = MonetaryAmount.ZERO;
        for (RentalPayment payment : getPayments()) {
            if (statusFilter.test(payment.getStatus())) {
                total = total.add(payment.getAmount());
            }
        }
        return total;
    }

    private static RentalReservation validateReservation(RentalReservation reservation) {
        final String paramName = "Rental contract reservation";
        DomainAssert.notNull(reservation, RentalContractErrorCode.INVALID_RESERVATION, paramName, null);

        return reservation;
    }

    private static MonetaryAmount validateTotalAmount(MonetaryAmount totalAmount) {
        final String paramName = "Rental contract total amount";
        DomainAssert.notNull(totalAmount, RentalContractErrorCode.INVALID_TOTAL_AMOUNT, paramName, null);
        DomainAssert.nonNegative(totalAmount.value(), RentalContractErrorCode.INVALID_TOTAL_AMOUNT, paramName, null);

        return totalAmount;
    }

    private static Instant validateDateSigned(Instant dateSigned) {
        final String paramName = "Rental contract date signed";
        DomainAssert.notNull(dateSigned, RentalContractErrorCode.INVALID_DATE_SIGNED, paramName, null);

        return dateSigned;
    }

    private static LocalDate validateVehicleReturnDate(LocalDate vehicleReturnDate, LocalDate rentalStartDate) {
        final String paramName = "Vehicle return date";
        DomainAssert.notNull(vehicleReturnDate, RentalContractErrorCode.INVALID_RETURN_DATE, paramName, null);
        DomainAssert.greaterThanOrEquals(
                vehicleReturnDate,
                rentalStartDate,
                RentalContractErrorCode.INVALID_RETURN_DATE,
                paramName,
                String.format("%s cannot be before the rental start date; was: %s.", paramName, vehicleReturnDate));

        return vehicleReturnDate;
    }

    private void throwIfClosed(@Nullable String message) {
        DomainAssert.condition(
                this.status != ContractStatus.CLOSED,
                RentalContractErrorCode.INVALID_STATUS,
                message != null ? message : "Operation cannot be performed on a closed rental contract.");
    }
}
