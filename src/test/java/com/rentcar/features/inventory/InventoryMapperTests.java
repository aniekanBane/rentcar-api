package com.rentcar.features.inventory;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleImage;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.api.ListVehiclesQuery;
import com.rentcar.features.inventory.api.SearchVehiclesQuery;
import com.rentcar.features.inventory.api.VehicleImageDetail;
import com.rentcar.features.inventory.models.VehicleSortBy;
import com.rentcar.features.inventory.models.VehicleSummaryView;
import com.rentcar.objectfactories.InventoryTestFactory;
import com.rentcar.objectfactories.OrganizationTestFactory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Unit test suite for {@link InventoryMapper}. */
class InventoryMapperTests {

    @Test
    void toVehicleDtoAndResponsesShouldMapAgencyWhenPresent() {
        var agency = OrganizationTestFactory.agencyBuilder().useSeed(1).build();
        var primaryImage = new VehicleImage("https://example.com/primary.jpg", "Front view");
        var secondaryImage = new VehicleImage("https://example.com/secondary.jpg", "Side view");
        var vehicle = InventoryTestFactory.vehicleBuilder()
                .useSeed(1)
                .agency(agency)
                .images(List.of(secondaryImage, primaryImage))
                .build();
        vehicle.setFeaturedImageLocation(primaryImage.getLocation());

        var dto = InventoryMapper.toVehicleDto(vehicle);
        var manageResponse = InventoryMapper.toVehicleResponse(dto);
        var publicResponse = InventoryMapper.toViewVehicleResponse(dto);

        assertThat(dto.agency()).isNotNull();
        assertThat(dto.agency().name()).isEqualTo(agency.getName());
        assertThat(dto.agency().address()).isEqualTo(agency.getAddress());
        assertThat(dto.agency().contactNumber()).isEqualTo(agency.getContactNumber());
        assertThat(dto.featuredImageLocation()).isEqualTo(primaryImage.getLocation());

        assertThat(manageResponse.agencyName()).isEqualTo(agency.getName());
        assertThat(manageResponse.vin()).isEqualTo(vehicle.getVin());
        assertThat(manageResponse.featuredImageLocation()).isEqualTo(primaryImage.getLocation());
        assertThat(manageResponse.images())
                .containsExactlyInAnyOrder(
                        new VehicleImageDetail(primaryImage.getLocation(), primaryImage.getAltText()),
                        new VehicleImageDetail(secondaryImage.getLocation(), secondaryImage.getAltText()));

        assertThat(publicResponse.make()).isEqualTo(vehicle.getMake());
        assertThat(publicResponse.dailyBaseRate())
                .isEqualByComparingTo(vehicle.getDailyBaseRate().value());
        assertThat(publicResponse.featuredImageLocation()).isEqualTo(primaryImage.getLocation());
        assertThat(publicResponse.agency()).isNotNull();
        assertThat(publicResponse.agency().name()).isEqualTo(agency.getName());
        assertThat(publicResponse.agency().contactNumber())
                .isEqualTo(agency.getContactNumber().value());
        assertThat(publicResponse.agency().address().city()).isEqualTo(agency.getCity());
        assertThat(publicResponse.agency().address().country())
                .isEqualTo(agency.getAddress().getCountry());
        assertThat(publicResponse.images())
                .containsExactlyInAnyOrder(
                        new VehicleImageDetail(primaryImage.getLocation(), primaryImage.getAltText()),
                        new VehicleImageDetail(secondaryImage.getLocation(), secondaryImage.getAltText()));
    }

    @Test
    void toVehicleDtoAndResponsesShouldHandleNullAgency() {
        var vehicle =
                InventoryTestFactory.vehicleBuilder().useSeed(2).agency(null).build();

        var dto = InventoryMapper.toVehicleDto(vehicle);
        var manageResponse = InventoryMapper.toVehicleResponse(dto);
        var publicResponse = InventoryMapper.toViewVehicleResponse(dto);

        assertThat(dto.agency()).isNull();
        assertThat(manageResponse.agencyId()).isNull();
        assertThat(manageResponse.agencyName()).isNull();
        assertThat(publicResponse.agency()).isNull();
    }

    @Test
    void toSummaryDtosShouldMapAgencyFieldsAndHandleNullAgency() {
        var vehicleId = UUID.randomUUID();
        var agencyId = UUID.randomUUID();

        var addressView = mock(VehicleSummaryView.AgencyView.AddressView.class);
        when(addressView.getCity()).thenReturn("Paris");

        var agencyView = mock(VehicleSummaryView.AgencyView.class);
        when(agencyView.getId()).thenReturn(agencyId);
        when(agencyView.getName()).thenReturn("Airport Branch");
        when(agencyView.getAddress()).thenReturn(addressView);

        var viewWithAgency = mockSummaryView(vehicleId, agencyView);
        var searchSummary = InventoryMapper.toVehicleSearchSummary(viewWithAgency);
        var listSummary = InventoryMapper.toVehicleListSummary(viewWithAgency);

        assertThat(searchSummary.vehicleId()).isEqualTo(vehicleId);
        assertThat(searchSummary.agencyId()).isEqualTo(agencyId);
        assertThat(searchSummary.agencyName()).isEqualTo("Airport Branch");
        assertThat(searchSummary.agencyCity()).isEqualTo("Paris");

        assertThat(listSummary.vehicleId()).isEqualTo(vehicleId);
        assertThat(listSummary.vin()).isEqualTo("1HGCM82633A004352");
        assertThat(listSummary.registrationNumber()).isEqualTo("AB-123-CD");
        assertThat(listSummary.status()).isEqualTo(VehicleStatus.AVAILABLE);
        assertThat(listSummary.agencyId()).isEqualTo(agencyId);
        assertThat(listSummary.agencyName()).isEqualTo("Airport Branch");

        var viewWithoutAgency = mockSummaryView(vehicleId, null);
        var searchWithoutAgency = InventoryMapper.toVehicleSearchSummary(viewWithoutAgency);
        var listWithoutAgency = InventoryMapper.toVehicleListSummary(viewWithoutAgency);

        assertThat(searchWithoutAgency.agencyId()).isNull();
        assertThat(searchWithoutAgency.agencyName()).isNull();
        assertThat(searchWithoutAgency.agencyCity()).isNull();
        assertThat(listWithoutAgency.agencyId()).isNull();
        assertThat(listWithoutAgency.agencyName()).isNull();
    }

    @Test
    void toVehicleListFilterShouldForceAvailableForSearchAndPreserveManageFieldsForList() {
        var agencyId = UUID.randomUUID();
        var searchQuery = SearchVehiclesQuery.builder()
                .sortBy(VehicleSortBy.DAILY_RATE_ASC)
                .search("sedan")
                .categories(List.of(VehicleCategory.SEDAN))
                .build();
        var listQuery = ListVehiclesQuery.builder()
                .sortBy(VehicleSortBy.YEAR_DESC)
                .search("suv")
                .statuses(List.of(VehicleStatus.MAINTENANCE))
                .agencies(List.of(agencyId))
                .build();

        var searchFilter = InventoryMapper.toVehicleListFilter(searchQuery);
        var listFilter = InventoryMapper.toVehicleListFilter(listQuery);

        assertThat(searchFilter.sortBy()).isEqualTo(VehicleSortBy.DAILY_RATE_ASC);
        assertThat(searchFilter.search()).isEqualTo("sedan");
        assertThat(searchFilter.statuses()).containsExactly(VehicleStatus.AVAILABLE);
        assertThat(searchFilter.agencies()).isNull();

        assertThat(listFilter.sortBy()).isEqualTo(VehicleSortBy.YEAR_DESC);
        assertThat(listFilter.search()).isEqualTo("suv");
        assertThat(listFilter.statuses()).containsExactly(VehicleStatus.MAINTENANCE);
        assertThat(listFilter.agencies()).containsExactly(agencyId);
    }

    private static VehicleSummaryView mockSummaryView(UUID vehicleId, VehicleSummaryView.AgencyView agencyView) {
        var view = mock(VehicleSummaryView.class);
        when(view.getId()).thenReturn(vehicleId);
        when(view.getVin()).thenReturn("1HGCM82633A004352");
        when(view.getRegistrationNumber()).thenReturn("AB-123-CD");
        when(view.getMake()).thenReturn("Toyota");
        when(view.getModel()).thenReturn("Corolla");
        when(view.getColor()).thenReturn("Silver");
        when(view.getYear()).thenReturn(2023);
        when(view.getCategory()).thenReturn(VehicleCategory.SEDAN);
        when(view.getDailyBaseRate()).thenReturn(MonetaryAmount.valueOf(55));
        when(view.getStatus()).thenReturn(VehicleStatus.AVAILABLE);
        when(view.getKilometersDriven()).thenReturn(12000.0);
        when(view.getFeaturedImageLocation()).thenReturn("https://example.com/car.jpg");
        when(view.getAgency()).thenReturn(agencyView);
        return view;
    }
}
