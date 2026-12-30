package com.rentcar.persistence.repositories;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.rentcar.TestcontainersConfiguration;
import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.persistence.config.JpaAuditingConfig;

import static org.assertj.core.api.Assertions.assertThat;

/** JPA slice integration test suite for {@link VehicleRepository}. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestcontainersConfiguration.class, JpaAuditingConfig.class})
class VehicleRepositoryTests {

    private static final String VIN = "1HGCM82633A004352";
    private static final String REGISTRATION_NUMBER = "AB-123-CD";
    private static final String PARKING_LOCATION = "A-01";
    private static final MonetaryAmount DAILY_RATE = new MonetaryAmount(new BigDecimal("49.99"));

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private VehicleRepository vehicleRepository;

    private static Vehicle createVehicle() {
        return new Vehicle(
                VIN,
                REGISTRATION_NUMBER,
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                DAILY_RATE,
                VehicleStatus.AVAILABLE);
    }

    @Test
    void existsByVinShouldReturnTrueWhenVinExists() {
        entityManager.persistAndFlush(createVehicle());

        assertThat(vehicleRepository.existsByVin(VIN)).isTrue();
    }

    @Test
    void existsByVinShouldReturnFalseWhenVinDoesNotExist() {
        entityManager.persistAndFlush(createVehicle());

        assertThat(vehicleRepository.existsByVin("2HGCM82633A004353")).isFalse();
    }

    @Test
    void existsByRegistrationNumberShouldReturnTrueWhenRegistrationNumberExists() {
        entityManager.persistAndFlush(createVehicle());

        assertThat(vehicleRepository.existsByRegistrationNumber(REGISTRATION_NUMBER))
                .isTrue();
    }

    @Test
    void existsByRegistrationNumberShouldReturnFalseWhenRegistrationNumberDoesNotExist() {
        entityManager.persistAndFlush(createVehicle());

        assertThat(vehicleRepository.existsByRegistrationNumber("ZZ-999-ZZ")).isFalse();
    }

    @Test
    void existsByParkingLocationShouldReturnTrueWhenParkingLocationExists() {
        var vehicle = createVehicle();
        vehicle.setParkingLocation(PARKING_LOCATION);
        entityManager.persistAndFlush(vehicle);

        assertThat(vehicleRepository.existsByParkingLocation(PARKING_LOCATION)).isTrue();
    }

    @Test
    void existsByParkingLocationShouldReturnFalseWhenParkingLocationDoesNotExist() {
        var vehicle = createVehicle();
        vehicle.setParkingLocation(PARKING_LOCATION);
        entityManager.persistAndFlush(vehicle);

        assertThat(vehicleRepository.existsByParkingLocation("B-99")).isFalse();
    }
}
