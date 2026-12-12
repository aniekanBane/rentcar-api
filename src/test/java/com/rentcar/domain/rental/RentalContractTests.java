package com.rentcar.domain.rental;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;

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

/** Unit test suite for {@link RentalContract}. */
class RentalContractTests {

    private static final Instant VALID_DATE_SIGNED = Instant.parse("2026-12-01T10:00:00Z");
    private static final Instant VALID_PAYMENT_DATE = Instant.parse("2026-12-01T10:05:00Z");
    private static final LocalDate VALID_START_DATE = LocalDate.of(2026, 12, 10);
    private static final LocalDate VALID_END_DATE = LocalDate.of(2026, 12, 14);
    private static final MonetaryAmount VALID_TOTAL = new MonetaryAmount(new BigDecimal("200.00"));

    private static RentalReservation createConfirmedReservation() {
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
                RentalPackage.DAILY, VALID_START_DATE, VALID_END_DATE, customer, vehicle);
        reservation.confirm();

        return reservation;
    }

    private static RentalContract createActiveContract(MonetaryAmount totalAmount) {
        return createConfirmedReservation().signContract(totalAmount, VALID_DATE_SIGNED);
    }

    @Test
    void constructorShouldInitializeAsActiveWhenValid() {
        // Arrange
        var reservation = createConfirmedReservation();

        // Act
        var contract = new RentalContract(reservation, VALID_TOTAL, VALID_DATE_SIGNED);

        // Assert
        assertThat(contract.getReservation()).isSameAs(reservation);
        assertThat(contract.getReservationId()).isEqualTo(reservation.getId());
        assertThat(contract.getRentalPackage()).isEqualTo(RentalPackage.DAILY);
        assertThat(contract.getRentalStartDate()).isEqualTo(VALID_START_DATE);
        assertThat(contract.getRentalEndDate()).isEqualTo(VALID_END_DATE);
        assertThat(contract.getTotalAmount()).isEqualTo(VALID_TOTAL);
        assertThat(contract.getDateSigned()).isEqualTo(VALID_DATE_SIGNED);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.ACTIVE);
        assertThat(contract.getVehicleReturnDate()).isNull();
        assertThat(contract.vehicleReturned()).isFalse();
        assertThat(contract.vehicleReturnedLate()).isFalse();
        assertThat(contract.getPayments()).isEmpty();
        assertThat(contract.getTotalPaid()).isEqualTo(MonetaryAmount.ZERO);
        assertThat(contract.getRemainingBalance()).isEqualTo(VALID_TOTAL);
        assertThat(contract.isFullyPaid()).isFalse();
    }

    @Test
    void constructorShouldThrowWhenTotalAmountIsNegative() {
        var reservation = createConfirmedReservation();
        var negativeAmount = new MonetaryAmount(new BigDecimal("-1.00"));

        assertThatThrownBy(() -> new RentalContract(reservation, negativeAmount, VALID_DATE_SIGNED))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_TOTAL_AMOUNT);
    }

    @Test
    void constructorShouldThrowWhenReservationIsNull() {
        assertThatThrownBy(() -> new RentalContract(null, VALID_TOTAL, VALID_DATE_SIGNED))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_RESERVATION);
    }

    @Test
    void constructorShouldThrowWhenTotalAmountIsNull() {
        var reservation = createConfirmedReservation();

        assertThatThrownBy(() -> new RentalContract(reservation, null, VALID_DATE_SIGNED))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_TOTAL_AMOUNT);
    }

    @Test
    void constructorShouldThrowWhenDateSignedIsNull() {
        var reservation = createConfirmedReservation();

        assertThatThrownBy(() -> new RentalContract(reservation, VALID_TOTAL, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_DATE_SIGNED);
    }

    @Test
    void getPaymentsShouldReturnUnmodifiableList() {
        var contract = createActiveContract(VALID_TOTAL);
        RentalPayment payment =
                contract.addPayment(new MonetaryAmount(new BigDecimal("50.00")), "TXN-1", VALID_PAYMENT_DATE);

        var payments = contract.getPayments();
        assertThatThrownBy(() -> payments.add(payment)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void getTotalPaidShouldOnlyCountApprovedPayments() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        RentalPayment approved =
                contract.addPayment(new MonetaryAmount(new BigDecimal("80.00")), "TXN-1", VALID_PAYMENT_DATE);
        RentalPayment declined =
                contract.addPayment(new MonetaryAmount(new BigDecimal("50.00")), "TXN-2", VALID_PAYMENT_DATE);
        contract.addPayment(
                new MonetaryAmount(new BigDecimal("40.00")), "TXN-3", VALID_PAYMENT_DATE); // remains PENDING

        approved.approve();
        declined.decline();

        // Assert
        assertThat(contract.getTotalPaid()).isEqualTo(new MonetaryAmount(new BigDecimal("80.00")));
        assertThat(contract.getRemainingBalance()).isEqualTo(new MonetaryAmount(new BigDecimal("120.00")));
        assertThat(contract.isFullyPaid()).isFalse();
    }

    @Test
    void closeShouldTransitionToClosedWhenFullyPaid() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        RentalPayment p1 =
                contract.addPayment(new MonetaryAmount(new BigDecimal("120.00")), "TXN-1", VALID_PAYMENT_DATE);
        RentalPayment p2 =
                contract.addPayment(new MonetaryAmount(new BigDecimal("80.00")), "TXN-2", VALID_PAYMENT_DATE);
        p1.approve();
        p2.approve();
        contract.recordReturn(VALID_END_DATE);

        // Act
        contract.close();

        // Assert
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.CLOSED);
        assertThat(contract.isFullyPaid()).isTrue();
    }

    @Test
    void closeShouldSucceedWhenTotalAmountIsZero() {
        // Arrange
        var contract = createActiveContract(MonetaryAmount.ZERO);
        contract.recordReturn(VALID_END_DATE);

        // Act
        contract.close();

        // Assert
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.CLOSED);
    }

    @Test
    void closeShouldThrowWhenVehicleHasNotBeenReturned() {
        // Arrange
        var contract = createActiveContract(MonetaryAmount.ZERO);

        // Act & Assert
        assertThatThrownBy(contract::close)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.VEHICLE_NOT_RETURNED);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.ACTIVE);
    }

    @Test
    void closeShouldThrowWhenContractHasUnpaidBalance() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        RentalPayment partial =
                contract.addPayment(new MonetaryAmount(new BigDecimal("100.00")), "TXN-1", VALID_PAYMENT_DATE);
        partial.approve();
        contract.recordReturn(VALID_END_DATE);

        // Act & Assert
        assertThatThrownBy(contract::close)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.UNPAID_BALANCE);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.ACTIVE);
    }

    @Test
    void closeShouldThrowWhenFullPaymentIsStillPending() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        contract.addPayment(VALID_TOTAL, "TXN-1", VALID_PAYMENT_DATE); // PENDING
        contract.recordReturn(VALID_END_DATE);

        // Act & Assert
        assertThatThrownBy(contract::close)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.UNPAID_BALANCE);
        assertThat(contract.getStatus()).isEqualTo(ContractStatus.ACTIVE);
    }

    @Test
    void closeShouldThrowWhenContractIsAlreadyClosed() {
        // Arrange
        var contract = createActiveContract(MonetaryAmount.ZERO);
        contract.recordReturn(VALID_END_DATE);
        contract.close();

        // Act & Assert
        assertThatThrownBy(contract::close)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_STATUS);
    }

    @Test
    void recordReturnShouldSetVehicleReturnDateWhenOnTime() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);

        // Act
        contract.recordReturn(VALID_END_DATE);

        // Assert
        assertThat(contract.getVehicleReturnDate()).isEqualTo(VALID_END_DATE);
        assertThat(contract.vehicleReturned()).isTrue();
        assertThat(contract.vehicleReturnedLate()).isFalse();
    }

    @Test
    void recordReturnShouldMarkReturnedLateWhenAfterRentalEndDate() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        LocalDate lateReturnDate = VALID_END_DATE.plusDays(2);

        // Act
        contract.recordReturn(lateReturnDate);

        // Assert
        assertThat(contract.getVehicleReturnDate()).isEqualTo(lateReturnDate);
        assertThat(contract.vehicleReturned()).isTrue();
        assertThat(contract.vehicleReturnedLate()).isTrue();
    }

    @Test
    void recordReturnShouldThrowWhenDateIsNull() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);

        // Act & Assert
        assertThatThrownBy(() -> contract.recordReturn(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_RETURN_DATE);
    }

    @Test
    void recordReturnShouldThrowWhenDateIsBeforeRentalStartDate() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        LocalDate beforeStart = VALID_START_DATE.minusDays(1);

        // Act & Assert
        assertThatThrownBy(() -> contract.recordReturn(beforeStart))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_RETURN_DATE);
    }

    @Test
    void recordReturnShouldThrowWhenAlreadyRecorded() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        contract.recordReturn(VALID_END_DATE);
        LocalDate nextDay = VALID_END_DATE.plusDays(1);

        // Act & Assert
        assertThatThrownBy(() -> contract.recordReturn(nextDay))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.RETURN_CONFLICT);
    }

    @Test
    void recordReturnShouldThrowWhenContractIsClosed() {
        // Arrange
        var contract = createActiveContract(MonetaryAmount.ZERO);
        contract.recordReturn(VALID_END_DATE);
        contract.close();

        // Act & Assert
        assertThatThrownBy(() -> contract.recordReturn(VALID_END_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_STATUS);
    }

    @Test
    void addPaymentShouldThrowWhenContractIsClosed() {
        // Arrange
        var contract = createActiveContract(MonetaryAmount.ZERO);
        contract.recordReturn(VALID_END_DATE);
        contract.close();
        var paymentAmount = new MonetaryAmount(new BigDecimal("10.00"));

        // Act & Assert
        assertThatThrownBy(() -> contract.addPayment(paymentAmount, "TXN-1", VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_STATUS);
    }

    @Test
    void addPaymentShouldThrowWhenTransactionReferenceIsDuplicate() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        var paymentAmount = new MonetaryAmount(new BigDecimal("50.00"));
        contract.addPayment(paymentAmount, "TXN-DUP", VALID_PAYMENT_DATE);

        // Act & Assert
        assertThatThrownBy(() -> contract.addPayment(paymentAmount, "TXN-DUP", VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.PAYMENT_CONFLICT);
    }

    @Test
    void addPaymentShouldThrowWhenAmountExceedsRemainingBalance() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        var tooMuch = new MonetaryAmount(new BigDecimal("200.01"));

        // Act & Assert
        assertThatThrownBy(() -> contract.addPayment(tooMuch, "TXN-OVER", VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_PAYMENT);
    }

    @Test
    void addPaymentShouldReserveCapacityForPendingPayments() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        contract.addPayment(new MonetaryAmount(new BigDecimal("150.00")), "TXN-1", VALID_PAYMENT_DATE);
        var excessSecondPending = new MonetaryAmount(new BigDecimal("50.01"));

        // Act & Assert
        assertThatThrownBy(() -> contract.addPayment(excessSecondPending, "TXN-2", VALID_PAYMENT_DATE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_PAYMENT);
    }

    @Test
    void addPaymentShouldAllowRetryAfterDeclinedPayment() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        RentalPayment declined = contract.addPayment(VALID_TOTAL, "TXN-FAIL", VALID_PAYMENT_DATE);
        declined.decline();

        // Act
        RentalPayment retry = contract.addPayment(VALID_TOTAL, "TXN-RETRY", VALID_PAYMENT_DATE);
        retry.approve();

        // Assert
        assertThat(contract.getTotalPaid()).isEqualTo(VALID_TOTAL);
        assertThat(contract.isFullyPaid()).isTrue();
    }

    @Test
    void setTotalAmountShouldUpdateTotalAmountWhenActive() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        var updatedTotal = new MonetaryAmount(new BigDecimal("250.00"));

        // Act
        contract.setTotalAmount(updatedTotal);

        // Assert
        assertThat(contract.getTotalAmount()).isEqualTo(updatedTotal);
        assertThat(contract.getRemainingBalance()).isEqualTo(updatedTotal);
    }

    @Test
    void setTotalAmountShouldThrowWhenContractIsClosed() {
        // Arrange
        var contract = createActiveContract(MonetaryAmount.ZERO);
        contract.recordReturn(VALID_END_DATE);
        contract.close();
        var updatedTotal = new MonetaryAmount(new BigDecimal("100.00"));

        // Act & Assert
        assertThatThrownBy(() -> contract.setTotalAmount(updatedTotal))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_STATUS);
    }

    @Test
    void setTotalAmountShouldThrowWhenTotalAmountIsNull() {
        var contract = createActiveContract(VALID_TOTAL);

        assertThatThrownBy(() -> contract.setTotalAmount(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_TOTAL_AMOUNT);
    }

    @Test
    void setTotalAmountShouldThrowWhenTotalAmountIsNegative() {
        var contract = createActiveContract(VALID_TOTAL);
        var negativeAmount = new MonetaryAmount(new BigDecimal("-1.00"));

        assertThatThrownBy(() -> contract.setTotalAmount(negativeAmount))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_TOTAL_AMOUNT);
    }

    @Test
    void setTotalAmountShouldThrowWhenLessThanCommittedPayments() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        RentalPayment approved =
                contract.addPayment(new MonetaryAmount(new BigDecimal("100.00")), "TXN-1", VALID_PAYMENT_DATE);
        approved.approve();
        contract.addPayment(new MonetaryAmount(new BigDecimal("50.00")), "TXN-2", VALID_PAYMENT_DATE); // PENDING
        var tooLow = new MonetaryAmount(new BigDecimal("149.99"));

        // Act & Assert
        assertThatThrownBy(() -> contract.setTotalAmount(tooLow))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalContractErrorCode.INVALID_TOTAL_AMOUNT);
    }

    @Test
    void setTotalAmountShouldSucceedWhenEqualToCommittedPaymentsAndIgnoreDeclined() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);
        RentalPayment approved =
                contract.addPayment(new MonetaryAmount(new BigDecimal("100.00")), "TXN-1", VALID_PAYMENT_DATE);
        approved.approve();
        RentalPayment declined =
                contract.addPayment(new MonetaryAmount(new BigDecimal("80.00")), "TXN-2", VALID_PAYMENT_DATE);
        declined.decline();
        var exactCommitted = new MonetaryAmount(new BigDecimal("100.00"));

        // Act
        contract.setTotalAmount(exactCommitted);

        // Assert
        assertThat(contract.getTotalAmount()).isEqualTo(exactCommitted);
        assertThat(contract.isFullyPaid()).isTrue();
    }

    @Test
    void recordReturnShouldAllowExactRentalStartDate() {
        // Arrange
        var contract = createActiveContract(VALID_TOTAL);

        // Act
        contract.recordReturn(VALID_START_DATE);

        // Assert
        assertThat(contract.getVehicleReturnDate()).isEqualTo(VALID_START_DATE);
        assertThat(contract.vehicleReturned()).isTrue();
        assertThat(contract.vehicleReturnedLate()).isFalse();
    }
}
