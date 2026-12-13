package com.rentcar.application.services.inventory;

import java.math.BigDecimal;
import java.util.List;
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
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleErrorCode;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;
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

    private static final String VALID_VIN = "1HGCM82633A004352";
    private static final String VALID_REG = "AB-123-CD";
    private static final MonetaryAmount DAILY_RATE = new MonetaryAmount(new BigDecimal("49.99"));
    private static final AddVehicleImageCommand PRIMARY_IMAGE =
            new AddVehicleImageCommand(true, "https://cdn.example.com/car-1.jpg", "Front view");
    private static final AddVehicleImageCommand SECONDARY_IMAGE =
            new AddVehicleImageCommand(false, "https://cdn.example.com/car-2.jpg", "Side view");

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private AgencyRepository agencyRepository;

    @InjectMocks
    private InventoryServiceImpl inventoryService;

    private static RegisterVehicleCommand validCommand(
            String vin, String parkingLocation, UUID agencyId, List<AddVehicleImageCommand> images) {
        return new RegisterVehicleCommand(
                vin,
                VALID_REG,
                "Toyota",
                "Corolla",
                "Silver",
                2023,
                VehicleCategory.SEDAN,
                DAILY_RATE,
                15000.0,
                45.0,
                parkingLocation,
                agencyId,
                images);
    }

    @Test
    void registerVehicleShouldThrowNullPointerExceptionWhenCommandIsNull() {
        assertThatThrownBy(() -> inventoryService.registerVehicle(null)).isInstanceOf(NullPointerException.class);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldPropagateDomainExceptionWhenVinIsInvalid() {
        var command = validCommand("INVALID", "A-01", null, List.of(PRIMARY_IMAGE));

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(VehicleErrorCode.INVALID_VIN);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowRuleViolationWhenImagesEmpty() {
        var command = validCommand(VALID_VIN, "A-01", null, List.of());

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(RuleViolationException.class)
                .extracting(ex -> ((RuleViolationException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.INVALID_IMAGE_COUNT);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowRuleViolationWhenMultiplePrimaryImagesProvided() {
        var secondPrimary = new AddVehicleImageCommand(true, "https://cdn.example.com/car-3.jpg", "Rear");
        var command = validCommand(VALID_VIN, "A-01", null, List.of(PRIMARY_IMAGE, secondPrimary));

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(RuleViolationException.class)
                .extracting(ex -> ((RuleViolationException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.MULTIPLE_FEATURED_IMAGES);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenVinAlreadyExists() {
        var command = validCommand("  1hgcm82633a004352 ", "A-01", null, List.of(PRIMARY_IMAGE));
        when(vehicleRepository.existsByVin(VALID_VIN)).thenReturn(true);

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ConflictException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.VIN_CONFLICT);

        verify(vehicleRepository, never()).save(any());
        verifyNoInteractions(agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenRegistrationNumberAlreadyExists() {
        var command = validCommand(VALID_VIN, "A-01", null, List.of(PRIMARY_IMAGE));
        when(vehicleRepository.existsByVin(VALID_VIN)).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(VALID_REG)).thenReturn(true);

        assertThatThrownBy(() -> inventoryService.registerVehicle(command))
                .isInstanceOf(ConflictException.class)
                .extracting(ex -> ((ConflictException) ex).getErrorCode())
                .isEqualTo(InventoryErrorCode.REGISTRATION_NUMBER_CONFLICT);

        verify(vehicleRepository, never()).save(any());
        verifyNoInteractions(agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenParkingLocationAlreadyExists() {
        var command = validCommand(VALID_VIN, "  A-01 ", null, List.of(PRIMARY_IMAGE));
        when(vehicleRepository.existsByVin(VALID_VIN)).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(VALID_REG)).thenReturn(false);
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
        var command = validCommand(VALID_VIN, "   ", null, List.of(PRIMARY_IMAGE));
        when(vehicleRepository.existsByVin(VALID_VIN)).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(VALID_REG)).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = inventoryService.registerVehicle(command);

        assertThat(result.parkingLocation()).isNull();
        verify(vehicleRepository, never()).existsByParkingLocation(any());
    }

    @Test
    void registerVehicleShouldThrowNotFoundWhenAgencyDoesNotExist() {
        var agencyId = UUID.randomUUID();
        var command = validCommand(VALID_VIN, "A-01", agencyId, List.of(PRIMARY_IMAGE));
        when(vehicleRepository.existsByVin(VALID_VIN)).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(VALID_REG)).thenReturn(false);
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
        var command = validCommand(VALID_VIN, "A-01", agencyId, List.of(SECONDARY_IMAGE, PRIMARY_IMAGE));

        when(vehicleRepository.existsByVin(VALID_VIN)).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(VALID_REG)).thenReturn(false);
        when(vehicleRepository.existsByParkingLocation("A-01")).thenReturn(false);
        when(agencyRepository.findById(agencyId)).thenReturn(Optional.of(agency));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = inventoryService.registerVehicle(command);

        assertThat(result.vin()).isEqualTo(VALID_VIN);
        assertThat(result.status()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(result.agencyName()).isEqualTo("Downtown Branch");
        assertThat(result.featuredImageLocation()).isEqualTo(PRIMARY_IMAGE.location());
        assertThat(result.images()).hasSize(2);
    }
}
