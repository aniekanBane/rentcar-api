package com.rentcar.application.services.inventory;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.support.TransactionTemplate;

import com.rentcar.TestcontainersConfiguration;
import com.rentcar.application.exceptions.ConflictException;
import com.rentcar.application.exceptions.NotFoundException;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.persistence.repositories.AgencyRepository;
import com.rentcar.persistence.repositories.VehicleRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Integration test suite for {@link InventoryService}, focusing on persistence and transactions. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class InventoryServiceIntegrationTests {

    private static final String VIN_1 = "1HGCM82633A004352";
    private static final String VIN_2 = "2HGCM82633A004353";
    private static final String REG_1 = "AB-123-CD";
    private static final String REG_2 = "EF-456-GH";
    private static final MonetaryAmount DAILY_RATE = new MonetaryAmount(new BigDecimal("59.99"));
    private static final AddVehicleImageCommand IMAGE_1 =
            new AddVehicleImageCommand(false, "https://cdn.example.com/1.jpg", "Side");
    private static final AddVehicleImageCommand IMAGE_2 =
            new AddVehicleImageCommand(true, "https://cdn.example.com/2.jpg", "Front");

    @Autowired
    private InventoryService inventoryService;

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private AgencyRepository agencyRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @BeforeEach
    void cleanDatabase() {
        vehicleRepository.deleteAll();
        agencyRepository.deleteAll();
    }

    private Agency persistAgency() {
        return agencyRepository.save(new Agency(
                "Airport Branch",
                new Address("FR", "Paris", "1 Airport Rd", "95700", "Val-d'Oise"),
                new PhoneNumber("+33148621234")));
    }

    @Test
    void registerVehicleShouldPersistVehicleImagesAgencyAndAuditFields() {
        var agency = persistAgency();
        var command = new RegisterVehicleCommand(
                "  1hgcm82633a004352 ",
                "  ab-123-cd ",
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                DAILY_RATE,
                1200.5,
                50.0,
                "A-01",
                agency.getId(),
                List.of(IMAGE_1, IMAGE_2));

        var result = inventoryService.registerVehicle(command);

        assertThat(result.vehicleId()).isNotNull();
        assertThat(result.vin()).isEqualTo(VIN_1);
        assertThat(result.registrationNumber()).isEqualTo(REG_1);
        assertThat(result.status()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(result.agencyId()).isEqualTo(agency.getId());
        assertThat(result.agencyName()).isEqualTo("Airport Branch");
        assertThat(result.featuredImageLocation()).isEqualTo(IMAGE_2.location());
        assertThat(result.images()).hasSize(2);
        assertThat(result.createdAt()).isNotNull();
        assertThat(result.lastModifiedAt()).isNotNull();

        transactionTemplate.executeWithoutResult(status -> {
            var persisted = vehicleRepository.findById(result.vehicleId()).orElseThrow();
            assertThat(persisted.getVin()).isEqualTo(VIN_1);
            assertThat(persisted.getRegistrationNumber()).isEqualTo(REG_1);
            assertThat(persisted.getParkingLocation()).isEqualTo("A-01");
            assertThat(persisted.getAgency()).isNotNull();
            assertThat(persisted.getAgency().getId()).isEqualTo(agency.getId());
            assertThat(persisted.getImages()).hasSize(2);
        });
    }

    @Test
    void registerVehicleShouldRejectDuplicateVinAndPreserveExistingRecord() {
        inventoryService.registerVehicle(new RegisterVehicleCommand(
                VIN_1,
                REG_1,
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                DAILY_RATE,
                null,
                null,
                "A-01",
                null,
                List.of(IMAGE_2)));

        var duplicateVinCommand = new RegisterVehicleCommand(
                VIN_1,
                REG_2,
                "Honda",
                "Civic",
                "Black",
                2024,
                VehicleCategory.CITY_CAR,
                DAILY_RATE,
                null,
                null,
                "A-02",
                null,
                List.of(IMAGE_2));

        assertThatThrownBy(() -> inventoryService.registerVehicle(duplicateVinCommand))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ConflictException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.VIN_CONFLICT);

        assertThat(vehicleRepository.count()).isEqualTo(1);
    }

    @Test
    void registerVehicleShouldNotPersistAnythingWhenAgencyDoesNotExist() {
        var command = new RegisterVehicleCommand(
                VIN_1,
                REG_1,
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                DAILY_RATE,
                null,
                null,
                "A-01",
                UUID.randomUUID(),
                List.of(IMAGE_2));

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(NotFoundException.class)
                .extracting(ex -> ((NotFoundException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.AGENCY_NOT_FOUND);

        assertThat(vehicleRepository.count()).isZero();
    }

    @Test
    void registerVehicleShouldParticipateInSurroundingTransactionAndRollbackOnFailure() {
        var command = new RegisterVehicleCommand(
                VIN_2,
                REG_2,
                "Renault",
                "Clio",
                "Blue",
                2024,
                VehicleCategory.CITY_CAR,
                DAILY_RATE,
                null,
                null,
                "B-01",
                null,
                List.of(IMAGE_2));

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
                    inventoryService.registerVehicle(command);
                    throw new IllegalStateException("Simulated downstream failure");
                }))
                .isInstanceOf(IllegalStateException.class);

        assertThat(vehicleRepository.existsByVin(VIN_2)).isFalse();
        assertThat(vehicleRepository.count()).isZero();
    }
}
