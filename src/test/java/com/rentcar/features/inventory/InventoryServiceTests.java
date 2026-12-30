package com.rentcar.features.inventory;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor.SpecificationFluentQuery;

import com.rentcar.application.exceptions.ApplicationException;
import com.rentcar.application.exceptions.ConflictException;
import com.rentcar.application.exceptions.NotFoundException;
import com.rentcar.application.exceptions.RuleViolationException;
import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleErrorCode;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.exceptions.DomainException;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.features.inventory.models.VehicleSortBy;
import com.rentcar.features.inventory.models.VehicleSummaryView;
import com.rentcar.features.inventory.services.InventoryErrorCode;
import com.rentcar.features.inventory.services.InventoryServiceImpl;
import com.rentcar.features.shared.models.PageCriteria;
import com.rentcar.objectfactories.InventoryTestFactory;
import com.rentcar.objectfactories.OrganizationTestFactory;
import com.rentcar.persistence.repositories.AgencyRepository;
import com.rentcar.persistence.repositories.VehicleRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Unit test suite for {@link InventoryServiceImpl}, focusing on validation and error branches. */
@ExtendWith(MockitoExtension.class)
class InventoryServiceTests {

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

        assertThrowsDomainError(() -> inventoryService.registerVehicle(command), VehicleErrorCode.INVALID_VIN);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowRuleViolationWhenImagesEmpty() {
        var command = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .images(List.of())
                .build();

        assertThrowsApplicationError(
                () -> inventoryService.registerVehicle(command),
                RuleViolationException.class,
                InventoryErrorCode.INVALID_IMAGE_COUNT);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowRuleViolationWhenMultiplePrimaryImagesProvided() {
        var firstPrimary = InventoryTestFactory.primaryAddVehicleImageCommand();
        var secondPrimary = InventoryTestFactory.primaryAddVehicleImageCommand();
        var command = InventoryTestFactory.validRegisterVehicleCommand().toBuilder()
                .images(List.of(firstPrimary, secondPrimary))
                .build();

        assertThrowsApplicationError(
                () -> inventoryService.registerVehicle(command),
                RuleViolationException.class,
                InventoryErrorCode.MULTIPLE_FEATURED_IMAGES);

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenVinAlreadyExists() {
        var base = InventoryTestFactory.validRegisterVehicleCommand();
        var command = base.toBuilder()
                .vin("  " + base.vin().toLowerCase(Locale.ROOT) + " ")
                .build();
        when(vehicleRepository.existsByVin(base.vin())).thenReturn(true);

        assertThrowsApplicationError(
                () -> inventoryService.registerVehicle(command),
                ConflictException.class,
                InventoryErrorCode.VIN_CONFLICT);

        verify(vehicleRepository, never()).save(any());
        verifyNoInteractions(agencyRepository);
    }

    @Test
    void registerVehicleShouldThrowConflictWhenRegistrationNumberAlreadyExists() {
        var command = InventoryTestFactory.validRegisterVehicleCommand();
        when(vehicleRepository.existsByVin(command.vin())).thenReturn(false);
        when(vehicleRepository.existsByRegistrationNumber(command.registrationNumber()))
                .thenReturn(true);

        assertThrowsApplicationError(
                () -> inventoryService.registerVehicle(command),
                ConflictException.class,
                InventoryErrorCode.REGISTRATION_NUMBER_CONFLICT);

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

        assertThrowsApplicationError(
                () -> inventoryService.registerVehicle(command),
                ConflictException.class,
                InventoryErrorCode.PARKING_LOCATION_CONFLICT);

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

        assertThrowsApplicationError(
                () -> inventoryService.registerVehicle(command),
                NotFoundException.class,
                InventoryErrorCode.AGENCY_NOT_FOUND);

        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void registerVehicleShouldReturnMappedDetailsWhenValidWithAgency() {
        var agencyId = UUID.randomUUID();
        var agency =
                OrganizationTestFactory.agencyBuilder().name("Downtown Branch").build();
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
        assertThat(result.agency()).isNotNull();
        assertThat(result.agency().name()).isEqualTo("Downtown Branch");
        assertThat(result.featuredImageLocation()).isEqualTo(primaryImage.location());
        assertThat(result.images()).hasSize(2);
    }

    @Test
    void getVehicleShouldThrowNullPointerExceptionWhenVehicleIdIsNull() {
        assertThatThrownBy(() -> inventoryService.getVehicle(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("vehicle id must not be null.");

        verifyNoInteractions(vehicleRepository, agencyRepository);
    }

    @Test
    void getVehicleShouldThrowNotFoundExceptionWhenVehicleDoesNotExist() {
        var vehicleId = UUID.randomUUID();
        when(vehicleRepository.findWithImagesAndAgencyById(vehicleId)).thenReturn(Optional.empty());

        assertThrowsApplicationError(
                () -> inventoryService.getVehicle(vehicleId),
                NotFoundException.class,
                InventoryErrorCode.VEHICLE_NOT_FOUND);
    }

    @Test
    void getVehicleShouldReturnMappedDtoWhenVehicleExists() {
        var vehicleId = UUID.randomUUID();
        var agency =
                OrganizationTestFactory.agencyBuilder().name("Downtown Branch").build();
        var vehicle = InventoryTestFactory.vehicleBuilder().agency(agency).build();
        when(vehicleRepository.findWithImagesAndAgencyById(vehicleId)).thenReturn(Optional.of(vehicle));

        var result = inventoryService.getVehicle(vehicleId);

        assertThat(result.vin()).isEqualTo(vehicle.getVin());
        assertThat(result.agency()).isNotNull();
        assertThat(result.agency().name()).isEqualTo("Downtown Branch");
        assertThat(result.agency().address()).isEqualTo(agency.getAddress());
        assertThat(result.agency().contactNumber()).isEqualTo(agency.getContactNumber());
        assertThat(result.images()).hasSameSizeAs(vehicle.getImages());
    }

    @Test
    void listVehiclesShouldThrowWhenFilterIsNull() {
        var pageCriteria = new PageCriteria();

        assertThatThrownBy(() -> inventoryService.listVehicles(null, pageCriteria))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("filter must not be null");

        verifyNoInteractions(vehicleRepository);
    }

    @Test
    void listVehiclesShouldThrowWhenPageCriteriaIsNull() {
        var filter = new VehicleListFilter();

        assertThatThrownBy(() -> inventoryService.listVehicles(filter, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("pageCriteria must not be null");

        verifyNoInteractions(vehicleRepository);
    }

    @ParameterizedTest
    @MethodSource("sortMappings")
    @SuppressWarnings("unchecked")
    void listVehiclesShouldMapSortByAndZeroBasedPageable(VehicleSortBy sortBy, Sort expectedSort) {
        var filter = new VehicleListFilter(sortBy);
        var pageCriteria = new PageCriteria(2, 15);

        SpecificationFluentQuery<Vehicle> fluentQuery = mock(SpecificationFluentQuery.class);
        SpecificationFluentQuery<VehicleSummaryView> projectedQuery = mock(SpecificationFluentQuery.class);
        when(fluentQuery.as(VehicleSummaryView.class)).thenReturn(projectedQuery);
        when(projectedQuery.page(any(Pageable.class))).thenReturn(Page.empty());
        when(vehicleRepository.findBy(any(Specification.class), any())).thenAnswer(invocation -> {
            Function<SpecificationFluentQuery<Vehicle>, Page<VehicleSummaryView>> queryFn = invocation.getArgument(1);
            return queryFn.apply(fluentQuery);
        });

        var result = inventoryService.listVehicles(filter, pageCriteria);

        var pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(projectedQuery).page(pageableCaptor.capture());

        assertThat(result).isEmpty();
        assertThat(pageableCaptor.getValue().getPageNumber()).isEqualTo(1);
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(15);
        assertThat(pageableCaptor.getValue().getSort()).isEqualTo(expectedSort);
    }

    private static List<Arguments> sortMappings() {
        return List.of(
                Arguments.of(VehicleSortBy.DAILY_RATE_ASC, Sort.by(Sort.Order.asc("dailyBaseRate"))),
                Arguments.of(VehicleSortBy.DAILY_RATE_DESC, Sort.by(Sort.Order.desc("dailyBaseRate"))),
                Arguments.of(VehicleSortBy.YEAR_ASC, Sort.by(Sort.Order.asc("year"))),
                Arguments.of(VehicleSortBy.YEAR_DESC, Sort.by(Sort.Order.desc("year"))),
                Arguments.of(VehicleSortBy.KILOMETRAGE_ASC, Sort.by(Sort.Order.asc("kilometersDriven"))),
                Arguments.of(VehicleSortBy.KILOMETRAGE_DESC, Sort.by(Sort.Order.desc("kilometersDriven"))),
                Arguments.of(VehicleSortBy.DEFAULT, Sort.by(Sort.Order.desc("lastModifiedAt"), Sort.Order.asc("id"))));
    }

    private static void assertThrowsDomainError(ThrowingCallable callable, String expectedErrorCode) {
        assertThatThrownBy(callable)
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(expectedErrorCode);
    }

    private static <T extends ApplicationException> void assertThrowsApplicationError(
            ThrowingCallable callable, Class<T> exceptionType, String expectedErrorCode) {
        assertThatThrownBy(callable)
                .isInstanceOf(exceptionType)
                .extracting(ex -> exceptionType.cast(ex).getErrorCode())
                .isEqualTo(expectedErrorCode);
    }
}
