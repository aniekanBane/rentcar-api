package com.rentcar.domain.inventory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link Vehicle}. */
class VehicleTests {

    private static final String VALID_VIN = "1HGCM82633A004352";
    private static final String VALID_REG = "AB-123-CD";
    private static final MonetaryAmount VALID_RATE = new MonetaryAmount(new BigDecimal("49.99"));

    private static Vehicle createValidVehicle() {
        return createValidVehicle(VehicleStatus.AVAILABLE);
    }

    private static Vehicle createValidVehicle(VehicleStatus status) {
        return new Vehicle(
                VALID_VIN, VALID_REG, "Toyota", "Corolla", "Silver", 2023, VehicleCategory.SEDAN, VALID_RATE, status);
    }

    @Test
    void constructorShouldNormalizeAndSetFieldsWhenValid() {
        // Arrange & Act
        var vehicle = new Vehicle(
                "  1hgcm82633a004352 ",
                "  ab-123-cd ",
                "  Toyota  ",
                "  Corolla  ",
                "  Silver  ",
                VehicleConstraint.YEAR_MIN_VALUE,
                VehicleCategory.SEDAN,
                VALID_RATE,
                VehicleStatus.AVAILABLE);

        // Assert
        assertThat(vehicle.getVin()).isEqualTo("1HGCM82633A004352");
        assertThat(vehicle.getRegistrationNumber()).isEqualTo("AB-123-CD");
        assertThat(vehicle.getMake()).isEqualTo("Toyota");
        assertThat(vehicle.getModel()).isEqualTo("Corolla");
        assertThat(vehicle.getColor()).isEqualTo("Silver");
        assertThat(vehicle.getYear()).isEqualTo(VehicleConstraint.YEAR_MIN_VALUE);
        assertThat(vehicle.getCategory()).isEqualTo(VehicleCategory.SEDAN);
        assertThat(vehicle.getDailyBaseRate()).isEqualTo(VALID_RATE);
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(
            strings = {
                "   ",
                "SHORT",
                "1HGCM82633A0043520",
                "1HGCM82633I004352",
                "1HGCM82633O004352",
                "1HGCM82633Q004352",
                "1HGCM82633A00435!"
            })
    void constructorShouldThrowWhenVinIsInvalid(String invalidVin) {
        assertThatThrownBy(() -> new Vehicle(
                        invalidVin,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_VIN);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenRegistrationNumberIsNullOrBlank(String invalidReg) {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        invalidReg,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_REGISTRATION_NUMBER);
    }

    @Test
    void constructorShouldThrowWhenRegistrationNumberExceedsMaxLength() {
        String tooLong = "A".repeat(VehicleConstraint.REG_NUM_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        tooLong,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_REGISTRATION_NUMBER);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenMakeIsNullOrBlank(String invalidMake) {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        invalidMake,
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_MAKE);
    }

    @Test
    void constructorShouldThrowWhenMakeExceedsMaxLength() {
        String tooLong = "a".repeat(VehicleConstraint.MAKE_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        tooLong,
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_MAKE);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenModelIsNullOrBlank(String invalidModel) {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        invalidModel,
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_MODEL);
    }

    @Test
    void constructorShouldThrowWhenModelExceedsMaxLength() {
        String tooLong = "a".repeat(VehicleConstraint.MODEL_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        tooLong,
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_MODEL);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenColorIsNullOrBlank(String invalidColor) {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        invalidColor,
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_COLOR);
    }

    @Test
    void constructorShouldThrowWhenColorExceedsMaxLength() {
        String tooLong = "a".repeat(VehicleConstraint.COLOR_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        tooLong,
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_COLOR);
    }

    @Test
    void constructorShouldThrowWhenYearIsBelowMinValue() {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        VehicleConstraint.YEAR_MIN_VALUE - 1,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_YEAR);
    }

    @Test
    void constructorShouldThrowWhenCategoryIsNull() {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        null,
                        VALID_RATE,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_CATEGORY);
    }

    @Test
    void constructorShouldThrowWhenDailyBaseRateIsNullOrNonPositive() {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        null,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_DAILY_BASE_RATE);

        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        MonetaryAmount.ZERO,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_DAILY_BASE_RATE);

        var negativeRate = new MonetaryAmount(new BigDecimal("-10.00"));
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        negativeRate,
                        VehicleStatus.AVAILABLE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_DAILY_BASE_RATE);
    }

    @Test
    void constructorShouldThrowWhenStatusIsNull() {
        assertThatThrownBy(() -> new Vehicle(
                        VALID_VIN,
                        VALID_REG,
                        "Toyota",
                        "Corolla",
                        "Silver",
                        2023,
                        VehicleCategory.SEDAN,
                        VALID_RATE,
                        null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_STATUS);
    }

    @Test
    void markAsRentedAndAvailableShouldTransitionStatusWhenValid() {
        // Arrange
        var vehicle = createValidVehicle();

        // Act & Assert
        vehicle.markAsRented();
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.RENTED);

        vehicle.markAsAvailable();
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
    }

    @Test
    void markAsRentedShouldThrowWhenUnderMaintenance() {
        // Arrange
        var vehicle = createValidVehicle();
        vehicle.startMaintenance(LocalDate.of(2026, 1, 10), "Oil change");

        // Act & Assert
        assertThatThrownBy(vehicle::markAsRented)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_STATUS_TRANSITION);
    }

    @Test
    void markAsAvailableShouldThrowWhenActiveMaintenanceExists() {
        // Arrange
        var vehicle = createValidVehicle();
        vehicle.startMaintenance(LocalDate.of(2026, 1, 10), "Brake inspection");

        // Act & Assert
        assertThatThrownBy(vehicle::markAsAvailable)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_STATUS_TRANSITION);
    }

    @Test
    void startAndCompleteMaintenanceShouldManageRecordAndStatus() {
        // Arrange
        var vehicle = createValidVehicle();
        var startDate = LocalDate.of(2026, 1, 10);
        var endDate = LocalDate.of(2026, 1, 12);

        // Act
        VehicleMaintenance newRecord = vehicle.startMaintenance(startDate, "  Tire replacement  ");

        // Assert
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.MAINTENANCE);
        assertThat(vehicle.getMaintenanceRecords()).containsExactly(newRecord);
        assertThat(newRecord.getVehicle()).isSameAs(vehicle);
        assertThat(newRecord.getDescription()).isEqualTo("Tire replacement");
        assertThat(newRecord.getEndDate()).isNull();

        // Act
        vehicle.completeMaintenance(endDate);

        // Assert
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(newRecord.getEndDate()).isEqualTo(endDate);
    }

    @Test
    void startMaintenanceShouldThrowWhenAlreadyUnderMaintenance() {
        // Arrange
        var vehicle = createValidVehicle();
        vehicle.startMaintenance(LocalDate.of(2026, 1, 10), "Brake inspection");
        var secondStartDate = LocalDate.of(2026, 1, 11);

        // Act & Assert
        assertThatThrownBy(() -> vehicle.startMaintenance(secondStartDate, "Oil change"))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_STATUS_TRANSITION);
    }

    @Test
    void completeMaintenanceShouldThrowWhenNoActiveMaintenanceExists() {
        // Arrange
        var vehicle = createValidVehicle();
        var endDate = LocalDate.of(2026, 1, 10);

        // Act & Assert
        assertThatThrownBy(() -> vehicle.completeMaintenance(endDate))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.MAINTENANCE_RECORD_NOT_FOUND);
    }

    @Test
    void addMaintenanceRecordShouldAddCompletedRecordWithoutChangingStatus() {
        // Arrange
        var vehicle = createValidVehicle();
        var startDate = LocalDate.of(2026, 1, 1);
        var endDate = LocalDate.of(2026, 1, 2);

        // Act
        vehicle.addMaintenanceRecord(startDate, "Routine check", endDate);

        // Assert
        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(vehicle.getMaintenanceRecords()).hasSize(1);
        assertThat(vehicle.getMaintenanceRecords().get(0).getEndDate()).isEqualTo(endDate);
    }

    @Test
    void getMaintenanceRecordShouldThrowWhenIdIsNullAndReturnEmptyWhenNotFound() {
        // Arrange
        var vehicle = createValidVehicle();
        vehicle.addMaintenanceRecord(LocalDate.of(2026, 1, 1), "Routine check", LocalDate.of(2026, 1, 2));

        // Act & Assert
        assertThatThrownBy(() -> vehicle.getMaintenanceRecord(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_MAINTENANCE_RECORD_ID);

        assertThat(vehicle.getMaintenanceRecord(UUID.randomUUID())).isEmpty();
    }

    @Test
    void getMaintenanceRecordsShouldReturnUnmodifiableList() {
        // Arrange
        var vehicle = createValidVehicle();
        var vehicleList = vehicle.getMaintenanceRecords();

        // Act & Assert
        assertThatThrownBy(vehicleList::clear).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void setKilometersDrivenShouldAcceptNullZeroAndPositiveValues() {
        // Arrange
        var vehicle = createValidVehicle();

        // Act & Assert
        vehicle.setKilometersDriven(0.0);
        assertThat(vehicle.getKilometersDriven()).isEqualTo(0.0);

        vehicle.setKilometersDriven(12500.5);
        assertThat(vehicle.getKilometersDriven()).isEqualTo(12500.5);

        vehicle.setKilometersDriven(null);
        assertThat(vehicle.getKilometersDriven()).isNull();
    }

    @ParameterizedTest
    @ValueSource(doubles = {-0.1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void setKilometersDrivenShouldThrowWhenNegativeOrNonFinite(double invalidValue) {
        // Arrange
        var vehicle = createValidVehicle();

        // Act & Assert
        assertThatThrownBy(() -> vehicle.setKilometersDriven(invalidValue))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_KILOMETERS_DRIVEN);
    }

    @Test
    void setRemainingFuelShouldAcceptNullZeroAndPositiveValues() {
        // Arrange
        var vehicle = createValidVehicle();

        // Act & Assert
        vehicle.setRemainingFuel(0.0);
        assertThat(vehicle.getRemainingFuel()).isEqualTo(0.0);

        vehicle.setRemainingFuel(45.5);
        assertThat(vehicle.getRemainingFuel()).isEqualTo(45.5);

        vehicle.setRemainingFuel(null);
        assertThat(vehicle.getRemainingFuel()).isNull();
    }

    @ParameterizedTest
    @ValueSource(doubles = {-1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void setRemainingFuelShouldThrowWhenNegativeOrNonFinite(double invalidValue) {
        // Arrange
        var vehicle = createValidVehicle();

        // Act & Assert
        assertThatThrownBy(() -> vehicle.setRemainingFuel(invalidValue))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_REMAINING_FUEL);
    }

    @Test
    void setParkingLocationShouldTrimAndNormalizeBlankToNull() {
        // Arrange
        var vehicle = createValidVehicle();

        // Act & Assert
        vehicle.setParkingLocation("  A-12  ");
        assertThat(vehicle.getParkingLocation()).isEqualTo("A-12");

        vehicle.setParkingLocation("   ");
        assertThat(vehicle.getParkingLocation()).isNull();

        vehicle.setParkingLocation(null);
        assertThat(vehicle.getParkingLocation()).isNull();
    }

    @Test
    void setParkingLocationShouldThrowWhenExceedingMaxLength() {
        // Arrange
        var vehicle = createValidVehicle();
        String tooLong = "A".repeat(VehicleConstraint.PARKING_LOCATION_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> vehicle.setParkingLocation(tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_PARKING_LOCATION);
    }

    @Test
    void addAndRemoveImagesShouldManageFeaturedImageAndLimit() {
        // Arrange
        var vehicle = createValidVehicle();
        var img1 = new VehicleImage("https://cdn.example.com/1.jpg", "Front");
        var img2 = new VehicleImage("https://cdn.example.com/2.jpg", "Side");

        // Act
        vehicle.addImage(img1);
        vehicle.addImage(img2);
        vehicle.addImage(new VehicleImage("https://cdn.example.com/1.jpg", "Duplicate"));

        // Assert
        assertThat(vehicle.getImages()).containsExactly(img1, img2);
        assertThat(vehicle.getFeaturedImageLocation()).isEqualTo(img1.getLocation());

        // Act: switch featured image with surrounding whitespace
        vehicle.setFeaturedImageLocation("  https://cdn.example.com/2.jpg  ");
        assertThat(vehicle.getFeaturedImageLocation()).isEqualTo(img2.getLocation());

        // Act: remove featured image -> falls back to remaining image
        vehicle.removeImage("  https://cdn.example.com/2.jpg ");
        assertThat(vehicle.getImages()).containsExactly(img1);
        assertThat(vehicle.getFeaturedImageLocation()).isEqualTo(img1.getLocation());

        // Act: remove last image -> featured becomes null
        vehicle.removeImage(img1.getLocation());
        assertThat(vehicle.getImages()).isEmpty();
        assertThat(vehicle.getFeaturedImageLocation()).isNull();
    }

    @Test
    void addImageShouldThrowWhenNullOrLimitExceeded() {
        // Arrange
        var vehicle = createValidVehicle();

        assertThatThrownBy(() -> vehicle.addImage(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_IMAGE);

        for (int i = 0; i < VehicleConstraint.IMAGES_MAX_COUNT; i++) {
            vehicle.addImage(new VehicleImage("https://cdn.example.com/" + i + ".jpg", null));
        }

        var newImage = new VehicleImage("https://cdn.example.com/extra.jpg", null);

        // Act & Assert
        assertThatThrownBy(() -> vehicle.addImage(newImage))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.IMAGES_LIMIT_EXCEEDED);
    }

    @Test
    void setFeaturedImageLocationShouldThrowWhenMissingOrBlank() {
        // Arrange
        var vehicle = createValidVehicle();

        // Act & Assert
        assertThatThrownBy(() -> vehicle.setFeaturedImageLocation("   "))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleImageErrorCode.INVALID_LOCATION);

        assertThatThrownBy(() -> vehicle.setFeaturedImageLocation("https://cdn.example.com/missing.jpg"))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.IMAGE_NOT_FOUND);
    }

    @Test
    void getImagesShouldReturnUnmodifiableList() {
        // Arrange
        var vehicle = createValidVehicle();
        var vehicleList = vehicle.getImages();

        // Act & Assert
        assertThatThrownBy(vehicleList::clear).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void setAgencyShouldSyncBidirectionalAssociation() {
        // Arrange
        var vehicle = createValidVehicle();
        var address = new Address("FR", "Paris", "10 Rue de Rivoli", "75001", null);
        var phone = PhoneNumber.of("+33142685500");
        var agency1 = new Agency("Paris Center", address, phone);
        var agency2 = new Agency("Lyon Part-Dieu", address, phone);

        assertThat(vehicle.getAgency()).isNull();

        // Act: assign to agency1
        vehicle.setAgency(agency1);
        vehicle.setAgency(agency1); // idempotent

        // Assert
        assertThat(vehicle.getAgency()).isSameAs(agency1);
        assertThat(agency1.getVehicles()).containsExactly(vehicle);

        // Act: reassign to agency2
        vehicle.setAgency(agency2);

        // Assert
        assertThat(vehicle.getAgency()).isSameAs(agency2);
        assertThat(agency1.getVehicles()).isEmpty();
        assertThat(agency2.getVehicles()).containsExactly(vehicle);

        // Act: unassign
        vehicle.setAgency(null);

        // Assert
        assertThat(vehicle.getAgency()).isNull();
        assertThat(agency2.getVehicles()).isEmpty();
    }
}
