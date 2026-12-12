package com.rentcar.domain.organization;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link Agency}. */
class AgencyTests {

    private static final Address VALID_ADDRESS = new Address("FR", "Paris", "10 Rue de Rivoli", "75001", null);
    private static final PhoneNumber VALID_PHONE = PhoneNumber.of("+33142685500");

    private static Agency createValidAgency(String name) {
        return new Agency(name, VALID_ADDRESS, VALID_PHONE);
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

    @Test
    void constructorShouldNormalizeAndSetFieldsWhenValid() {
        // Arrange & Act
        var agency = new Agency("  Paris Center  ", VALID_ADDRESS, VALID_PHONE);

        // Assert
        assertThat(agency.getName()).isEqualTo("Paris Center");
        assertThat(agency.getAddress()).isEqualTo(VALID_ADDRESS);
        assertThat(agency.getCity()).isEqualTo("Paris");
        assertThat(agency.getContactNumber()).isEqualTo(VALID_PHONE);
        assertThat(agency.getEmployees()).isEmpty();
        assertThat(agency.getVehicles()).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenNameIsNullOrBlank(String invalidName) {
        assertThatThrownBy(() -> new Agency(invalidName, VALID_ADDRESS, VALID_PHONE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_NAME);
    }

    @Test
    void constructorShouldThrowWhenNameExceedsMaxLength() {
        String tooLong = "A".repeat(Agency.NAME_MAX_LENGTH + 1);

        assertThatThrownBy(() -> new Agency(tooLong, VALID_ADDRESS, VALID_PHONE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_NAME);
    }

    @Test
    void constructorShouldThrowWhenAddressIsNull() {
        assertThatThrownBy(() -> new Agency("Paris Center", null, VALID_PHONE))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_ADDRESS);
    }

    @Test
    void constructorShouldThrowWhenContactNumberIsNull() {
        assertThatThrownBy(() -> new Agency("Paris Center", VALID_ADDRESS, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_CONTACT_NUMBER);
    }

    @Test
    void setNameShouldTrimAndValidate() {
        // Arrange
        var agency = createValidAgency("Paris Center");

        // Act
        agency.setName("  Lyon Part-Dieu  ");

        // Assert
        assertThat(agency.getName()).isEqualTo("Lyon Part-Dieu");

        assertThatThrownBy(() -> agency.setName("   "))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_NAME);
    }

    @Test
    void setAddressShouldUpdateAddressAndCityAndThrowWhenNull() {
        // Arrange
        var agency = createValidAgency("Paris Center");
        var newAddress = new Address("FR", "Lyon", "15 Rue de la République", "69001", null);

        // Act
        agency.setAddress(newAddress);

        // Assert
        assertThat(agency.getAddress()).isEqualTo(newAddress);
        assertThat(agency.getCity()).isEqualTo("Lyon");

        assertThatThrownBy(() -> agency.setAddress(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_ADDRESS);
    }

    @Test
    void setContactNumberShouldUpdateAndThrowWhenNull() {
        // Arrange
        var agency = createValidAgency("Paris Center");
        var newPhone = PhoneNumber.of("+33472103040");

        // Act
        agency.setContactNumber(newPhone);

        // Assert
        assertThat(agency.getContactNumber()).isEqualTo(newPhone);

        assertThatThrownBy(() -> agency.setContactNumber(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_CONTACT_NUMBER);
    }

    @Test
    void getEmployeesAndGetVehiclesShouldReturnUnmodifiableLists() {
        // Arrange
        var agency = createValidAgency("Paris Center");
        var employees = agency.getEmployees();
        var vehicles = agency.getVehicles();

        // Act & Assert
        assertThatThrownBy(employees::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(vehicles::clear).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void addAndRemoveVehicleShouldSyncBidirectionalAssociation() {
        // Arrange
        var agency1 = createValidAgency("Paris Center");
        var agency2 = createValidAgency("Lyon Part-Dieu");
        var vehicle = createValidVehicle();

        // Act: add to agency1
        agency1.addVehicle(vehicle);
        agency1.addVehicle(vehicle); // idempotent

        // Assert
        assertThat(agency1.getVehicles()).containsExactly(vehicle);
        assertThat(vehicle.getAgency()).isSameAs(agency1);

        // Act: reassign via agency2
        agency2.addVehicle(vehicle);

        // Assert
        assertThat(agency1.getVehicles()).isEmpty();
        assertThat(agency2.getVehicles()).containsExactly(vehicle);
        assertThat(vehicle.getAgency()).isSameAs(agency2);

        // Act: remove from agency2
        agency2.removeVehicle(vehicle);

        // Assert
        assertThat(agency2.getVehicles()).isEmpty();
        assertThat(vehicle.getAgency()).isNull();
    }

    @Test
    void addAndRemoveVehicleShouldThrowWhenNull() {
        // Arrange
        var agency = createValidAgency("Paris Center");

        // Act & Assert
        assertThatThrownBy(() -> agency.addVehicle(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_VEHICLE_REFERENCE);

        assertThatThrownBy(() -> agency.removeVehicle(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AgencyErrorCode.INVALID_VEHICLE_REFERENCE);
    }
}
