package com.rentcar.features.inventory;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rentcar.application.exceptions.ConflictException;
import com.rentcar.application.exceptions.NotFoundException;
import com.rentcar.application.exceptions.RuleViolationException;
import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleErrorCode;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;
import com.rentcar.features.inventory.services.InventoryErrorCode;
import com.rentcar.features.inventory.services.InventoryServiceImpl;
import com.rentcar.objectfactories.InventoryTestFactory;
import com.rentcar.persistence.repositories.AgencyRepository;
import com.rentcar.persistence.repositories.VehicleRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit test suite for {@link InventoryServiceImpl}, focusing on validation and error branches. */
@ExtendWith(MockitoExtension.class)
class InventoryServiceImplTests {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private AgencyRepository agencyRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    @Test
    void registerVehicleShouldThrowNullPointerExceptionWhenCommandIsNull() {
        assertThatThrownBy(() -> inventoryService.registerVehicle(null)).isInstanceOf(NullPointerException.class);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldPropagateDomainExceptionWhenVinIsInvalid() {
        var command = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .vin("INVALID")
                .build();

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_VIN);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowRuleViolationWhenImagesEmpty() {
        var command = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .images(List.of())
                .build();

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(RuleViolationException.class)
                .extracting(ex -> ((RuleViolationException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.INVALID_IMAGE_COUNT);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowRuleViolationWhenMultiplePrimaryImagesProvided() {
        var firstPrimary = InventoryTestFactory.primaryAddVehicleImageCommand();
        var secondPrimary = InventoryTestFactory.primaryAddVehicleImageCommand();
        var command = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .images(List.of(firstPrimary, secondPrimary))
                .build();

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(RuleViolationException.class)
                .extracting(ex -> ((RuleViolationException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.MULTIPLE_FEATURED_IMAGES);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenVinAlreadyExists() {
        var base = InventoryTestFactory.validRegisterVehicleCommand();
        var command = base.toBuilder()
                .vin("  " + base.vin().toLowerCase(Locale.ROOT) + " ")
                .build();
        when(vehicleRepository.existsByVin(base.vin())).thenReturn(true);

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ConflictException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.VIN_CONFLICT);

        verify(vehicleRepository, never()).save(any());
        verifyNoInteractions(agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenRegistrationNumberAlreadyExists() {
        var command = InventoryTestFactory.validRegisterVehicleCommand();
        when(vehicleRepository.existsByVin(command.vin())).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(command.registrationNumber()))
                .thenReturn(true);

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ConflictException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.REGISTRATION_NUMBER_CONFLICT);

        verify(vehicleRepository, never()).save(any());
        verifyNoInteractions(agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenParkingLocationAlreadyExists() {
        var command = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .parkingLocation("  A-01 ")
                .build();
        when(vehicleRepository.existsByVin(command.vin())).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(command.registrationNumber()))
                .thenReturn(false);
        when(vehicleRepository.existsByParkingLocation("A-01")).thenReturn(true);

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ConflictException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.PARKING_LOCATION_CONFLICT);

        verify(vehicleRepository, never()).save(any());
        verifyNoInteractions(agencyRepository);
    }

    @Test
    void registerVehicleShouldSkipParkingLocationCheckWhenBlankOrNull() {
        var command = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .parkingLocation("   ")
                .build();
        when(vehicleRepository.existsByVin(command.vin())).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(command.registrationNumber()))
                .thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = inventoryService.registerVehicle(command);

        assertThat(result.parkingLocation()).isNull();
        verify(vehicleRepository, never()).existsByParkingLocation(any());
    }

    @Test
    void registerVehicleShouldThrowNotFoundWhenAgencyDoesNotExist() {
        var agencyId = UUID.randomUUID();
        var command = InventoryTestFactory.validRegisterVehicleCommand(agencyId).toBuilder()
                .parkingLocation("A-01")
                .build();
        when(vehicleRepository.existsByVin(command.vin())).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(command.registrationNumber()))
                .thenReturn(false);
        when(vehicleRepository.existsByParkingLocation("A-01")).thenReturn(false);
        when(agencyRepository.findById(agencyId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(NotFoundException.class)
                .extracting(ex -> ((NotFoundException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.AGENCY_NOT_FOUND);

        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void registerVehicleShouldReturnMappedDetailsWhenValidWithAgency() {
        var agencyId = UUID.randomUUID();
        var agency = new Agency(
                "Downtown Branch",
                new Address("FR", "Paris", "123 Main St", "75001", "Ile-de-France"),
                new PhoneNumber("+33123456789"));
        var primaryImage = InventoryTestFactory.primaryAddVehicleImageCommand();
        var secondaryImage = InventoryTestFactory.addVehicleImageCommand();
        var command = InventoryTestFactory.validRegisterVehicleCommand(agencyId).toBuilder()
                .parkingLocation("A-01")
                .images(List.of(secondaryImage, primaryImage))
                .build();

        when(vehicleRepository.existsByVin(command.vin())).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(command.registrationNumber()))
                .thenReturn(false);
        when(vehicleRepository.existsByParkingLocation("A-01")).thenReturn(false);
        when(agencyRepository.findById(agencyId)).thenReturn(Optional.of(agency));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = inventoryService.registerVehicle(command);

        assertThat(result.vin()).isEqualTo(command.vin());
        assertThat(result.status()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(result.agencyName()).isEqualTo("Downtown Branch");
        assertThat(result.featuredImageLocation()).isEqualTo(primaryImage.location());
        assertThat(result.images()).hasSize(2);
    }
}
