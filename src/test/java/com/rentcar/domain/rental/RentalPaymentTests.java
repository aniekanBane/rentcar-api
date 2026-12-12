package com.rentcar.domain.rental;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.customer.Customer;
import com.rentcar.domain.customer.CustomerAddress;
import com.rentcar.domain.customer.DriverLicense;
import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.EmailAddress;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link RentalPayment}. */
class RentalPaymentTests {

    private static final Instant VALID_DATE_SIGNED = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant VALID_PAYMENT_DATE = Instant.parse("2026-12-01T10:05:00Z");
    private static final MonetaryAmount VALID_AMOUNT = new MonetaryAmount(new BigDecimal("100.00"));

    private static RentalContract createActiveContract() {
        var customer = new Customer(
                "Doe",
                "John",
                LocalDate.of(1995, 6, 15),
                new EmailAddress("john.doe@example.com"),
                new PhoneNumber("+33612345678"),
                new DriverLicense("AB-123-CD", YearMonth.of(2028, 12)),
                new CustomerAddress("FR", "Paris", "10 Rue de Rivoli", "75001", null, false));
        var vehicle = new Vehicle(
                "1HGCM82633A004352",
                "AB-123-CD",
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                new MonetaryAmount(new BigDecimal("49.99")),
                VehicleStatus.AVAILABLE);
        var reservation = new RentalReservation(
                RentalPackage.DAILY,
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 14),
                customer,
                vehicle);
        reservation.confirm();

        return reservation.signContract(new MonetaryAmount(new BigDecimal("200.00")), VALID_DATE_SIGNED);
    }

    @Test
    void constructorShouldTrimReferenceAndSetFieldsWhenValid() {
        // Arrange
        var contract = createActiveContract();

        // Act
        var payment =
                new RentalPayment(contract, VALID_AMOUNT, "  TXN-123  ", PaymentStatus.PENDING, VALID_PAYMENT_DATE);

        // Assert
        assertThat(payment.getContract()).isSameAs(contract);
        assertThat(payment.getContractId()).isEqualTo(contract.getId());
        assertThat(payment.getAmount()).isEqualTo(VALID_AMOUNT);
        assertThat(payment.getTransactionReference()).isEqualTo("TXN-123");
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getPaymentDate()).isEqualTo(VALID_PAYMENT_DATE);
    }

    @Test
    void constructorShouldThrowWhenContractIsNull() {
        assertThatThrownBy(() ->
                        new RentalPayment(null, VALID_AMOUNT, "TXN-123", PaymentStatus.PENDING, VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_CONTRACT);
    }

    @Test
    void constructorShouldThrowWhenAmountIsNull() {
        var contract = createActiveContract();

        assertThatThrownBy(
                        () -> new RentalPayment(contract, null, "TXN-123", PaymentStatus.PENDING, VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_AMOUNT);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.00", "-10.00"})
    void constructorShouldThrowWhenAmountIsZeroOrNegative(String amountValue) {
        var contract = createActiveContract();
        var invalidAmount = new MonetaryAmount(new BigDecimal(amountValue));

        assertThatThrownBy(() -> new RentalPayment(
                        contract, invalidAmount, "TXN-123", PaymentStatus.PENDING, VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_AMOUNT);
    }

    @Test
    void constructorShouldThrowWhenStatusIsNull() {
        var contract = createActiveContract();

        assertThatThrownBy(() -> new RentalPayment(contract, VALID_AMOUNT, "TXN-123", null, VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_STATUS);
    }

    @Test
    void constructorShouldThrowWhenPaymentDateIsNull() {
        var contract = createActiveContract();

        assertThatThrownBy(() -> new RentalPayment(contract, VALID_AMOUNT, "TXN-123", PaymentStatus.PENDING, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_PAYMENT_DATE);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenTransactionReferenceIsNullOrBlank(String invalidRef) {
        var contract = createActiveContract();

        assertThatThrownBy(() -> new RentalPayment(
                        contract, VALID_AMOUNT, invalidRef, PaymentStatus.PENDING, VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_TRANSACTION_REFERENCE);
    }

    @Test
    void constructorShouldThrowWhenTransactionReferenceExceedsMaxLength() {
        var contract = createActiveContract();
        String tooLong = "X".repeat(RentalPayment.TRANSACTION_REFERENCE_MAX_LENGTH + 1);

        assertThatThrownBy(() ->
                        new RentalPayment(contract, VALID_AMOUNT, tooLong, PaymentStatus.PENDING, VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_TRANSACTION_REFERENCE);
    }

    @Test
    void approveShouldSetStatusToApproved() {
        var contract = createActiveContract();
        var payment = new RentalPayment(contract, VALID_AMOUNT, "TXN-123", PaymentStatus.PENDING, VALID_PAYMENT_DATE);

        payment.approve();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.APPROVED);
    }

    @Test
    void declineShouldSetStatusToDeclined() {
        var contract = createActiveContract();
        var payment = new RentalPayment(contract, VALID_AMOUNT, "TXN-123", PaymentStatus.PENDING, VALID_PAYMENT_DATE);

        payment.decline();

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.DECLINED);
    }

    @ParameterizedTest
    @EnumSource(
            value = PaymentStatus.class,
            names = {"APPROVED", "DECLINED"})
    void approveShouldThrowWhenStatusIsNotPending(PaymentStatus status) {
        var contract = createActiveContract();
        var payment = new RentalPayment(contract, VALID_AMOUNT, "TXN-123", status, VALID_PAYMENT_DATE);

        assertThatThrownBy(payment::approve)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_STATUS_TRANSITION);
    }

    @ParameterizedTest
    @EnumSource(
            value = PaymentStatus.class,
            names = {"APPROVED", "DECLINED"})
    void declineShouldThrowWhenStatusIsNotPending(PaymentStatus status) {
        var contract = createActiveContract();
        var payment = new RentalPayment(contract, VALID_AMOUNT, "TXN-123", status, VALID_PAYMENT_DATE);

        assertThatThrownBy(payment::decline)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalPaymentErrorCode.INVALID_STATUS_TRANSITION);
    }
}
