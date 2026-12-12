package com.rentcar.domain.rental;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.CheckConstraint;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.AuditableEntity;
import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.MonetaryAmount;

/** Represents a payment made on a {@link RentalContract}. */
@Entity
@Table(
        name = "rental_payment",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_rental_payment_transaction_reference",
                    columnNames = {"transaction_reference"})
        })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RentalPayment extends AuditableEntity {

    public static final int TRANSACTION_REFERENCE_MAX_LENGTH = 32;

    @Column(nullable = false, updatable = false, length = TRANSACTION_REFERENCE_MAX_LENGTH)
    private String transactionReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(
            nullable = false,
            updatable = false,
            precision = MonetaryAmount.PRECISION,
            scale = MonetaryAmount.SCALE,
            check = @CheckConstraint(name = "ck_rental_payment_amount", constraint = "amount > 0"))
    private MonetaryAmount amount;

    @Column(nullable = false, updatable = false)
    private Instant paymentDate;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false, updatable = false)
    private RentalContract contract;

    RentalPayment(
            RentalContract contract,
            MonetaryAmount amount,
            String transactionReference,
            PaymentStatus status,
            Instant paymentDate) {
        this.contract = validateContract(contract);
        this.amount = validateAmount(amount);
        this.status = validateStatus(status);
        this.paymentDate = validatePaymentDate(paymentDate);
        this.transactionReference = validateTransactionReference(transactionReference);
    }

    public UUID getContractId() {
        return this.contract.getId();
    }

    public void approve() {
        DomainAssert.condition(
                this.status == PaymentStatus.PENDING,
                RentalPaymentErrorCode.INVALID_STATUS_TRANSITION,
                "Cannot approve a payment that is not in PENDING status.");

        this.status = PaymentStatus.APPROVED;
    }

    public void decline() {
        DomainAssert.condition(
                this.status == PaymentStatus.PENDING,
                RentalPaymentErrorCode.INVALID_STATUS_TRANSITION,
                "Cannot decline a payment that is not in PENDING status.");

        this.status = PaymentStatus.DECLINED;
    }

    private static RentalContract validateContract(RentalContract contract) {
        final String paramName = "Rental payment contract";
        DomainAssert.notNull(contract, RentalPaymentErrorCode.INVALID_CONTRACT, paramName, null);

        return contract;
    }

    private static MonetaryAmount validateAmount(MonetaryAmount amount) {
        final String paramName = "Rental payment amount";
        DomainAssert.notNull(amount, RentalPaymentErrorCode.INVALID_AMOUNT, paramName, null);
        DomainAssert.positive(amount.value(), RentalPaymentErrorCode.INVALID_AMOUNT, paramName, null);

        return amount;
    }

    private static PaymentStatus validateStatus(PaymentStatus status) {
        final String paramName = "Rental payment status";
        DomainAssert.notNull(status, RentalPaymentErrorCode.INVALID_STATUS, paramName, null);

        return status;
    }

    private static Instant validatePaymentDate(Instant paymentDate) {
        final String paramName = "Rental payment date";
        DomainAssert.notNull(paymentDate, RentalPaymentErrorCode.INVALID_PAYMENT_DATE, paramName, null);

        return paymentDate;
    }

    private static String validateTransactionReference(String transactionReference) {
        final String paramName = "Rental payment transaction reference";

        String trimmed = transactionReference != null ? transactionReference.trim() : null;
        DomainAssert.notEmpty(trimmed, RentalPaymentErrorCode.INVALID_TRANSACTION_REFERENCE, paramName, null);
        DomainAssert.hasMaxLength(
                trimmed,
                TRANSACTION_REFERENCE_MAX_LENGTH,
                RentalPaymentErrorCode.INVALID_TRANSACTION_REFERENCE,
                paramName,
                null);

        return trimmed;
    }
}
