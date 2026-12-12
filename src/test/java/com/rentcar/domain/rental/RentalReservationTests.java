package com.rentcar.domain.rental;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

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

/** Unit test suite for {@link RentalReservation}. */
class RentalReservationTests {

    private static final LocalDate VALID_START_DATE = LocalDate.of(2026, 12, 10);
    private static final LocalDate VALID_END_DATE = LocalDate.of(2026, 12, 14);
    private static final Instant VALID_DATE_SIGNED = Instant.parse("2026-12-01T10:00:00Z");
    private static final MonetaryAmount VALID_TOTAL = new MonetaryAmount(new BigDecimal("200.00"));

    private static Customer createValidCustomer() {
        return new Customer(
                "Doe",
                "John",
                LocalDate.of(1995, 6, 15),
                new EmailAddress("john.doe@example.com"),
                new PhoneNumber("+33612345678"),
                new DriverLicense("AB-123-CD", YearMonth.of(2028, 12)),
                new CustomerAddress("FR", "Paris", "10 Rue de Rivoli", "75001", null, false));
    }

    private static Vehicle createValidVehicle() {
        return new Vehicle(
                "1HGCM82633A004352",
                "AB-123-CD",
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                new MonetaryAmount(new BigDecimal("49.99")),
                VehicleStatus.AVAILABLE);
    }

    private static RentalReservation createReservation(ReservationStatus status) {
        var reservation = new RentalReservation(
                RentalPackage.DAILY, VALID_START_DATE, VALID_END_DATE, createValidCustomer(), createValidVehicle());
        switch (status) {
            case PENDING -> {}
            case CONFIRMED -> reservation.confirm();
            case CANCELLED -> reservation.cancel();
            case COMPLETED -> {
                reservation.confirm();
                RentalContract contract = reservation.signContract(MonetaryAmount.ZERO, VALID_DATE_SIGNED);
                contract.recordReturn(VALID_END_DATE);
                contract.close();
                reservation.complete();
            }
        }
        return reservation;
    }

    @Test
    void constructorShouldSetFieldsAndGenerateReservationNumberWhenValid() {
        // Arrange
        var customer = createValidCustomer();
        var vehicle = createValidVehicle();

        // Act
        var reservation =
                new RentalReservation(RentalPackage.WEEKLY, VALID_START_DATE, VALID_END_DATE, customer, vehicle);

        // Assert
        assertThat(reservation.getRentalPackage()).isEqualTo(RentalPackage.WEEKLY);
        assertThat(reservation.getRentalStartDate()).isEqualTo(VALID_START_DATE);
        assertThat(reservation.getRentalEndDate()).isEqualTo(VALID_END_DATE);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(reservation.getCustomer()).isSameAs(customer);
        assertThat(reservation.getVehicle()).isSameAs(vehicle);
        assertThat(reservation.getCustomerId()).isEqualTo(customer.getId());
        assertThat(reservation.getVehicleId()).isEqualTo(vehicle.getId());
        assertThat(reservation.getContract()).isNull();
        assertThat(reservation.getReservationNumber())
                .hasSize(RentalReservation.RESERVATION_NUMBER_LENGTH)
                .matches(RentalReservation.RESERVATION_NUMBER_REGEX);
    }

    @Test
    void constructorShouldAllowSameStartAndEndDate() {
        // Arrange & Act
        var reservation = new RentalReservation(
                RentalPackage.DAILY, VALID_START_DATE, VALID_START_DATE, createValidCustomer(), createValidVehicle());

        // Assert
        assertThat(reservation.getRentalEndDate()).isEqualTo(VALID_START_DATE);
    }

    @Test
    void constructorShouldThrowWhenRentalPackageIsNull() {
        var customer = createValidCustomer();
        var vehicle = createValidVehicle();

        assertThatThrownBy(() -> new RentalReservation(null, VALID_START_DATE, VALID_END_DATE, customer, vehicle))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_RENTAL_PACKAGE);
    }

    @Test
    void constructorShouldThrowWhenRentalStartDateIsNull() {
        var customer = createValidCustomer();
        var vehicle = createValidVehicle();

        assertThatThrownBy(() -> new RentalReservation(RentalPackage.DAILY, null, VALID_END_DATE, customer, vehicle))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_RENTAL_START_DATE);
    }

    @Test
    void constructorShouldThrowWhenRentalEndDateIsNull() {
        var customer = createValidCustomer();
        var vehicle = createValidVehicle();

        assertThatThrownBy(() -> new RentalReservation(RentalPackage.DAILY, VALID_START_DATE, null, customer, vehicle))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_RENTAL_END_DATE);
    }

    @Test
    void constructorShouldThrowWhenRentalEndDateIsBeforeStartDate() {
        LocalDate beforeStart = VALID_START_DATE.minusDays(1);
        var customer = createValidCustomer();
        var vehicle = createValidVehicle();

        assertThatThrownBy(
                        () -> new RentalReservation(RentalPackage.DAILY, VALID_START_DATE, beforeStart, customer, vehicle))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_RENTAL_END_DATE);
    }

    @Test
    void constructorShouldThrowWhenCustomerIsNull() {
        var vehicle = createValidVehicle();

        assertThatThrownBy(
                        () -> new RentalReservation(RentalPackage.DAILY, VALID_START_DATE, VALID_END_DATE, null, vehicle))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_CUSTOMER);
    }

    @Test
    void constructorShouldThrowWhenVehicleIsNull() {
        var customer = createValidCustomer();

        assertThatThrownBy(
                        () -> new RentalReservation(RentalPackage.DAILY, VALID_START_DATE, VALID_END_DATE, customer, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_VEHICLE);
    }

    @Test
    void confirmShouldTransitionFromPendingToConfirmed() {
        var reservation = createReservation(ReservationStatus.PENDING);

        reservation.confirm();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CONFIRMED);
    }

    @ParameterizedTest
    @EnumSource(
            value = ReservationStatus.class,
            names = {"CONFIRMED", "CANCELLED", "COMPLETED"})
    void confirmShouldThrowWhenNotPending(ReservationStatus status) {
        var reservation = createReservation(status);

        assertThatThrownBy(reservation::confirm)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_STATUS);
    }

    @ParameterizedTest
    @EnumSource(
            value = ReservationStatus.class,
            names = {"PENDING", "CONFIRMED"})
    void cancelShouldTransitionFromPendingOrConfirmedToCancelled(ReservationStatus status) {
        var reservation = createReservation(status);

        reservation.cancel();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }

    @ParameterizedTest
    @EnumSource(
            value = ReservationStatus.class,
            names = {"CANCELLED", "COMPLETED"})
    void cancelShouldThrowWhenAlreadyCancelledOrCompleted(ReservationStatus status) {
        var reservation = createReservation(status);
        String expectedErrorCode = status == ReservationStatus.COMPLETED
                ? RentalReservationErrorCode.CONTRACT_CONFLICT
                : RentalReservationErrorCode.INVALID_STATUS;

        assertThatThrownBy(reservation::cancel)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(expectedErrorCode);
    }

    @Test
    void cancelShouldThrowWhenContractIsSigned() {
        var reservation = createReservation(ReservationStatus.CONFIRMED);
        reservation.signContract(VALID_TOTAL, VALID_DATE_SIGNED);

        assertThatThrownBy(reservation::cancel)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.CONTRACT_CONFLICT);
    }

    @Test
    void completeShouldTransitionFromConfirmedToCompletedWhenContractIsClosed() {
        var reservation = createReservation(ReservationStatus.CONFIRMED);
        RentalContract contract = reservation.signContract(MonetaryAmount.ZERO, VALID_DATE_SIGNED);
        contract.recordReturn(VALID_END_DATE);
        contract.close();

        reservation.complete();

        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.COMPLETED);
    }

    @ParameterizedTest
    @EnumSource(
            value = ReservationStatus.class,
            names = {"PENDING", "CANCELLED"})
    void completeShouldThrowWhenContractIsNotSigned(ReservationStatus status) {
        var reservation = createReservation(status);

        assertThatThrownBy(reservation::complete)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.CONTRACT_CONFLICT);
    }

    @Test
    void completeShouldThrowWhenContractIsOpen() {
        var reservation = createReservation(ReservationStatus.CONFIRMED);
        reservation.signContract(VALID_TOTAL, VALID_DATE_SIGNED);

        assertThatThrownBy(reservation::complete)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_STATUS);
    }

    @Test
    void completeShouldThrowWhenAlreadyCompleted() {
        var reservation = createReservation(ReservationStatus.COMPLETED);

        assertThatThrownBy(reservation::complete)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_STATUS);
    }

    @Test
    void signContractShouldCreateAndAttachContractWhenConfirmed() {
        // Arrange
        var reservation = createReservation(ReservationStatus.CONFIRMED);

        // Act
        RentalContract contract = reservation.signContract(VALID_TOTAL, VALID_DATE_SIGNED);

        // Assert
        assertThat(reservation.getContract()).isSameAs(contract);
        assertThat(contract.getReservation()).isSameAs(reservation);
        assertThat(contract.getTotalAmount()).isEqualTo(VALID_TOTAL);
        assertThat(contract.getDateSigned()).isEqualTo(VALID_DATE_SIGNED);
    }

    @ParameterizedTest
    @EnumSource(
            value = ReservationStatus.class,
            names = {"PENDING", "CANCELLED", "COMPLETED"})
    void signContractShouldThrowWhenReservationIsNotConfirmed(ReservationStatus status) {
        var reservation = createReservation(status);

        assertThatThrownBy(() -> reservation.signContract(VALID_TOTAL, VALID_DATE_SIGNED))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.INVALID_STATUS);
    }

    @Test
    void signContractShouldThrowWhenContractAlreadySigned() {
        // Arrange
        var reservation = createReservation(ReservationStatus.CONFIRMED);
        reservation.signContract(VALID_TOTAL, VALID_DATE_SIGNED);

        // Act & Assert
        assertThatThrownBy(() -> reservation.signContract(VALID_TOTAL, VALID_DATE_SIGNED))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(RentalReservationErrorCode.CONTRACT_CONFLICT);
    }
}
