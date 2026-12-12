package com.rentcar.domain.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link VehicleMaintenance}. */
class VehicleMaintenanceTests {

    private static final LocalDate START_DATE = LocalDate.of(2026, 1, 10);

    private static Vehicle createVehicle() {
        return new Vehicle(
                "1HGCM82633A004352",
                "AB-123-CD",
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                new MonetaryAmount(new BigDecimal("50.00")),
                VehicleStatus.AVAILABLE);
    }

    @Test
    void constructorShouldTrimDescriptionAndSetFieldsWhenValid() {
        // Arrange
        var vehicle = createVehicle();

        // Act
        var newRecord = new VehicleMaintenance(vehicle, START_DATE, "  Annual inspection  ");

        // Assert
        assertThat(newRecord.getVehicle()).isSameAs(vehicle);
        assertThat(newRecord.getStartDate()).isEqualTo(START_DATE);
        assertThat(newRecord.getEndDate()).isNull();
        assertThat(newRecord.getDescription()).isEqualTo("Annual inspection");
    }

    @Test
    void constructorShouldThrowWhenVehicleIsNull() {
        assertThatThrownBy(() -> new VehicleMaintenance(null, START_DATE, "Oil change"))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleMaintenanceErrorCode.INVALID_VEHICLE_REFERENCE);
    }

    @Test
    void constructorShouldThrowWhenStartDateIsNull() {
        var vehicle = createVehicle();

        assertThatThrownBy(() -> new VehicleMaintenance(vehicle, null, "Oil change"))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleMaintenanceErrorCode.INVALID_START_DATE);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void constructorShouldThrowWhenDescriptionIsNullOrBlank(String invalidDescription) {
        var vehicle = createVehicle();

        assertThatThrownBy(() -> new VehicleMaintenance(vehicle, START_DATE, invalidDescription))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleMaintenanceErrorCode.INVALID_DESCRIPTION);
    }

    @Test
    void constructorShouldThrowWhenDescriptionExceedsMaxLength() {
        var vehicle = createVehicle();
        String tooLong = "a".repeat(VehicleMaintenance.DESCRIPTION_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new VehicleMaintenance(vehicle, START_DATE, tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleMaintenanceErrorCode.INVALID_DESCRIPTION);
    }

    @Test
    void setEndDateShouldAllowSameDayOrAfterStartDate() {
        // Arrange
        var newRecord = new VehicleMaintenance(createVehicle(), START_DATE, "Oil change");

        // Act & Assert
        newRecord.setEndDate(START_DATE);
        assertThat(newRecord.getEndDate()).isEqualTo(START_DATE);

        var later = START_DATE.plusDays(3);
        newRecord.setEndDate(later);
        assertThat(newRecord.getEndDate()).isEqualTo(later);
    }

    @Test
    void setEndDateShouldThrowWhenNullOrBeforeStartDate() {
        // Arrange
        var newRecord = new VehicleMaintenance(createVehicle(), START_DATE, "Oil change");

        // Act & Assert
        assertThatThrownBy(() -> newRecord.setEndDate(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleMaintenanceErrorCode.INVALID_END_DATE);

        var before = START_DATE.minusDays(1);
        assertThatThrownBy(() -> newRecord.setEndDate(before))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleMaintenanceErrorCode.INVALID_END_DATE);
    }

    @Test
    void setDescriptionShouldTrimAndValidate() {
        // Arrange
        var newRecord = new VehicleMaintenance(createVehicle(), START_DATE, "Oil change");

        // Act & Assert
        newRecord.setDescription("  Brake pads  ");
        assertThat(newRecord.getDescription()).isEqualTo("Brake pads");

        assertThatThrownBy(() -> newRecord.setDescription("   "))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleMaintenanceErrorCode.INVALID_DESCRIPTION);
    }
}
