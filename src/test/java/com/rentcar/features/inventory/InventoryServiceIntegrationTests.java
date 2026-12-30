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
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.models.VehicleDto;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.features.inventory.models.VehicleSortBy;
import com.rentcar.features.inventory.services.InventoryErrorCode;
import com.rentcar.features.inventory.services.InventoryService;
import com.rentcar.features.shared.models.PageCriteria;
import com.rentcar.objectfactories.InventoryTestFactory;
import com.rentcar.objectfactories.OrganizationTestFactory;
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
        return agencyRepository.save(OrganizationTestFactory.validAgency());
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
        assertAgencyMatches(result.agency(), agency);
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

    @Test
    void listVehiclesShouldPaginateSortAndFilterPersistedVehicles() {
        var agency = agencyRepository.save(OrganizationTestFactory.validAgency());

        for (int i = 0; i < 6; i++) {
            var cmd = InventoryTestFactory.validRegisterVehicleCommand(agency.getId()).toBuilder()
                    .make("Toyota")
                    .model("Model-" + i)
                    .year(2020 + i)
                    .category(VehicleCategory.SEDAN)
                    .dailyRate(MonetaryAmount.valueOf(40 + (i * 10)))
                    .kilometersDriven(10_000.0 + (i * 5_000))
                    .build();
            inventoryService.registerVehicle(cmd);
        }

        var page1 = inventoryService.listVehicles(
                new VehicleListFilter(VehicleSortBy.DAILY_RATE_ASC), new PageCriteria(1, 5));
        var page2 = inventoryService.listVehicles(
                new VehicleListFilter(VehicleSortBy.DAILY_RATE_ASC), new PageCriteria(2, 5));

        assertThat(page1.getTotalElements()).isEqualTo(6);
        assertThat(page1.getTotalPages()).isEqualTo(2);
        assertThat(page1.getContent())
                .hasSize(5)
                .extracting(v -> v.getDailyBaseRate().value().intValue())
                .containsExactly(40, 50, 60, 70, 80);
        assertThat(page1.getContent().getFirst().getAgency()).isNotNull();
        assertThat(page1.getContent().getFirst().getAgency().getId()).isEqualTo(agency.getId());

        assertThat(page2.getContent())
                .hasSize(1)
                .extracting(v -> v.getDailyBaseRate().value().intValue())
                .containsExactly(90);

        var filtered = inventoryService.listVehicles(
                VehicleListFilter.builder()
                        .sortBy(VehicleSortBy.YEAR_DESC)
                        .statuses(List.of(VehicleStatus.AVAILABLE))
                        .minYear(2023)
                        .build(),
                new PageCriteria(1, 5));

        assertThat(filtered.getContent()).extracting(v -> v.getYear()).containsExactly(2025, 2024, 2023);
    }

    @Test
    void getVehicleShouldReturnPersistedVehicleWithImagesAndAgencyOutsideTransaction() {
        var agency = persistAgency();
        var secondaryImage = InventoryTestFactory.addVehicleImageCommand();
        var primaryImage = InventoryTestFactory.primaryAddVehicleImageCommand();
        var command = InventoryTestFactory.validRegisterVehicleCommand(agency.getId()).toBuilder()
                .images(List.of(secondaryImage, primaryImage))
                .build();
        var registered = inventoryService.registerVehicle(command);

        var fetched = inventoryService.getVehicle(registered.vehicleId());

        assertThat(fetched.vehicleId()).isEqualTo(registered.vehicleId());
        assertThat(fetched.vin()).isEqualTo(registered.vin());
        assertAgencyMatches(fetched.agency(), agency);
        assertThat(fetched.images()).hasSize(2);
        assertThat(fetched.featuredImageLocation()).isEqualTo(primaryImage.location());
    }

    @Test
    void getVehicleShouldThrowNotFoundExceptionWhenVehicleDoesNotExist() {
        assertThatThrownBy(() -> inventoryService.getVehicle(UUID.randomUUID()))
                .isInstanceOf(NotFoundException.class)
                .extracting(ex -> ((NotFoundException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.VEHICLE_NOT_FOUND);
    }

    private static void assertAgencyMatches(VehicleDto.AgencyInfo actual, Agency expected) {
        assertThat(actual).isNotNull();
        assertThat(actual.id()).isEqualTo(expected.getId());
        assertThat(actual.name()).isEqualTo(expected.getName());
        assertThat(actual.address()).isEqualTo(expected.getAddress());
        assertThat(actual.contactNumber()).isEqualTo(expected.getContactNumber());
    }
}
