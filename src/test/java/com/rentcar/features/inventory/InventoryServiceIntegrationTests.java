package com.rentcar.features.inventory;

import java.util.List;
import java.util.Locale;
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
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.features.inventory.services.InventoryErrorCode;
import com.rentcar.features.inventory.services.InventoryService;
import com.rentcar.objectfactories.InventoryTestFactory;
import com.rentcar.persistence.repositories.AgencyRepository;
import com.rentcar.persistence.repositories.VehicleRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Integration test suite for {@link InventoryService}, focusing on persistence and transactions. */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class InventoryServiceIntegrationTests {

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
        var base = InventoryTestFactory.validRegisterVehicleCommand(agency.getId());
        var secondaryImage = InventoryTestFactory.addVehicleImageCommand();
        var primaryImage = InventoryTestFactory.primaryAddVehicleImageCommand();
        var command = base.toBuilder()
                .vin("  " + base.vin().toLowerCase(Locale.ROOT) + " ")
                .registrationNumber("  " + base.registrationNumber().toLowerCase(Locale.ROOT) + " ")
                .parkingLocation("A-01")
                .images(List.of(secondaryImage, primaryImage))
                .build();

        var result = inventoryService.registerVehicle(command);

        assertThat(result.vehicleId()).isNotNull();
        assertThat(result.vin()).isEqualTo(base.vin());
        assertThat(result.registrationNumber()).isEqualTo(base.registrationNumber());
        assertThat(result.status()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(result.agencyId()).isEqualTo(agency.getId());
        assertThat(result.agencyName()).isEqualTo("Airport Branch");
        assertThat(result.featuredImageLocation()).isEqualTo(primaryImage.location());
        assertThat(result.images()).hasSize(2);
        assertThat(result.createdAt()).isNotNull();
        assertThat(result.lastModifiedAt()).isNotNull();

        transactionTemplate.executeWithoutResult(status -> {
            var persisted = vehicleRepository.findById(result.vehicleId()).orElseThrow();
            assertThat(persisted.getVin()).isEqualTo(base.vin());
            assertThat(persisted.getRegistrationNumber()).isEqualTo(base.registrationNumber());
            assertThat(persisted.getParkingLocation()).isEqualTo("A-01");
            assertThat(persisted.getAgency()).isNotNull();
            assertThat(persisted.getAgency().getId()).isEqualTo(agency.getId());
            assertThat(persisted.getImages()).hasSize(2);
        });
    }

    @Test
    void registerVehicleShouldRejectDuplicateVinAndPreserveExistingRecord() {
        var existing = InventoryTestFactory.validRegisterVehicleCommand();
        inventoryService.registerVehicle(existing);

        var duplicateVinCommand = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .vin(existing.vin())
                .build();

        assertThatThrownBy(() -> inventoryService.registerVehicle(duplicateVinCommand))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ConflictException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.VIN_CONFLICT);

        assertThat(vehicleRepository.count()).isEqualTo(1);
    }

    @Test
    void registerVehicleShouldNotPersistAnythingWhenAgencyDoesNotExist() {
        var command = InventoryTestFactory.validRegisterVehicleCommand(UUID.randomUUID());

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(NotFoundException.class)
                .extracting(ex -> ((NotFoundException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.AGENCY_NOT_FOUND);

        assertThat(vehicleRepository.count()).isZero();
    }

    @Test
    void registerVehicleShouldParticipateInSurroundingTransactionAndRollbackOnFailure() {
        var command = InventoryTestFactory.validRegisterVehicleCommand();

        assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
                    inventoryService.registerVehicle(command);
                    throw new IllegalStateException("Simulated downstream failure");
                }))
                .isInstanceOf(IllegalStateException.class);

        assertThat(vehicleRepository.existsByVin(command.vin())).isFalse();
        assertThat(vehicleRepository.count()).isZero();
    }
}
