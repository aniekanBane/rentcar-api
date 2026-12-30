package com.rentcar.features.inventory;

import java.util.List;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleImage;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.api.AgencyDetail;
import com.rentcar.features.inventory.api.ListVehiclesQuery;
import com.rentcar.features.inventory.api.RegisterVehicleRequest;
import com.rentcar.features.inventory.api.SearchVehiclesQuery;
import com.rentcar.features.inventory.api.VehicleFilterQuery;
import com.rentcar.features.inventory.api.VehicleImageDetail;
import com.rentcar.features.inventory.api.VehicleImageEntry;
import com.rentcar.features.inventory.api.VehicleListSummary;
import com.rentcar.features.inventory.api.VehicleResponse;
import com.rentcar.features.inventory.api.VehicleSearchSummary;
import com.rentcar.features.inventory.api.ViewVehicleResponse;
import com.rentcar.features.inventory.models.AddVehicleImageCommand;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;
import com.rentcar.features.inventory.models.VehicleDto;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.features.inventory.models.VehicleSummaryView;
import com.rentcar.features.shared.api.AddressDetail;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class InventoryMapper {

    public static RegisterVehicleCommand toCommand(RegisterVehicleRequest request) {
        return new RegisterVehicleCommand(
                request.vin(),
                request.registrationNumber(),
                request.make(),
                request.model(),
                request.color(),
                request.year(),
                request.category(),
                new MonetaryAmount(request.dailyBaseRate()),
                request.kilometersDriven(),
                request.remainingFuel(),
                request.parkingLocation(),
                request.agencyId(),
                request.images().stream().map(entry -> toCommand(entry)).toList());
    }

    private static AddVehicleImageCommand toCommand(VehicleImageEntry entry) {
        return new AddVehicleImageCommand(entry.isPrimary(), entry.location(), entry.altText());
    }

    public static VehicleDto toVehicleDto(Vehicle vehicle) {
        var agency = vehicle.getAgency();
        var agencyInfo = agency != null
                ? new VehicleDto.AgencyInfo(
                        agency.getId(), agency.getName(), agency.getAddress(), agency.getContactNumber())
                : null;

        return new VehicleDto(
                vehicle.getId(),
                vehicle.getVin(),
                vehicle.getRegistrationNumber(),
                vehicle.getMake(),
                vehicle.getModel(),
                vehicle.getColor(),
                vehicle.getYear(),
                vehicle.getCategory(),
                vehicle.getDailyBaseRate(),
                vehicle.getStatus(),
                vehicle.getKilometersDriven(),
                vehicle.getRemainingFuel(),
                vehicle.getParkingLocation(),
                agencyInfo,
                vehicle.getFeaturedImageLocation(),
                List.copyOf(vehicle.getImages()),
                vehicle.getCreatedAt(),
                vehicle.getLastModifiedAt());
    }

    public static VehicleResponse toVehicleResponse(VehicleDto dto) {
        var agency = dto.agency();

        return new VehicleResponse(
                dto.vehicleId(),
                dto.vin(),
                dto.registrationNumber(),
                dto.make(),
                dto.model(),
                dto.color(),
                dto.year(),
                dto.category(),
                dto.dailyBaseRate().value(),
                dto.status(),
                dto.kilometersDriven(),
                dto.remainingFuel(),
                dto.parkingLocation(),
                agency != null ? agency.id() : null,
                agency != null ? agency.name() : null,
                dto.featuredImageLocation(),
                dto.images().stream().map(image -> toVehicleImageDetail(image)).toList(),
                dto.createdAt(),
                dto.lastModifiedAt());
    }

    public static ViewVehicleResponse toViewVehicleResponse(VehicleDto dto) {
        var agency = dto.agency();

        return new ViewVehicleResponse(
                dto.vehicleId(),
                dto.make(),
                dto.model(),
                dto.color(),
                dto.year(),
                dto.category(),
                dto.dailyBaseRate().value(),
                dto.kilometersDriven(),
                agency != null ? toAgencyDetail(agency) : null,
                dto.featuredImageLocation(),
                dto.images().stream().map(InventoryMapper::toVehicleImageDetail).toList());
    }

    private static AgencyDetail toAgencyDetail(VehicleDto.AgencyInfo agency) {
        var address = agency.address();
        var addressDetail = new AddressDetail(
                address.getCountry(),
                address.getCity(),
                address.getLine(),
                address.getStateOrProvince(),
                address.getPostalCode());

        return new AgencyDetail(
                agency.id(),
                agency.name(),
                addressDetail,
                agency.contactNumber().value());
    }

    private static VehicleImageDetail toVehicleImageDetail(VehicleImage image) {
        return new VehicleImageDetail(image.getLocation(), image.getAltText());
    }

    public static VehicleSearchSummary toVehicleSearchSummary(VehicleSummaryView view) {
        var agency = view.getAgency();

        return new VehicleSearchSummary(
                view.getId(),
                view.getMake(),
                view.getModel(),
                view.getColor(),
                view.getYear(),
                view.getCategory(),
                view.getDailyBaseRate().value(),
                view.getKilometersDriven(),
                view.getFeaturedImageLocation(),
                agency != null ? agency.getId() : null,
                agency != null ? agency.getName() : null,
                agency != null ? agency.getAddress().getCity() : null);
    }

    public static VehicleListSummary toVehicleListSummary(VehicleSummaryView view) {
        var agency = view.getAgency();

        return new VehicleListSummary(
                view.getId(),
                view.getVin(),
                view.getRegistrationNumber(),
                view.getMake(),
                view.getModel(),
                view.getColor(),
                view.getYear(),
                view.getCategory(),
                view.getDailyBaseRate().value(),
                view.getStatus(),
                view.getKilometersDriven(),
                view.getFeaturedImageLocation(),
                agency != null ? agency.getId() : null,
                agency != null ? agency.getName() : null);
    }

    public static VehicleListFilter toVehicleListFilter(SearchVehiclesQuery apiFilter) {
        return toBaseFilterBuilder(apiFilter)
                .statuses(List.of(VehicleStatus.AVAILABLE))
                .build();
    }

    public static VehicleListFilter toVehicleListFilter(ListVehiclesQuery apiFilter) {
        return toBaseFilterBuilder(apiFilter)
                .statuses(apiFilter.statuses())
                .agencies(apiFilter.agencies())
                .build();
    }

    private static VehicleListFilter.VehicleListFilterBuilder toBaseFilterBuilder(VehicleFilterQuery apiFilter) {
        return VehicleListFilter.builder()
                .sortBy(apiFilter.sortBy())
                .search(apiFilter.search())
                .minYear(apiFilter.minYear())
                .maxYear(apiFilter.maxYear())
                .minDailyRate(apiFilter.minDailyRate())
                .maxDailyRate(apiFilter.maxDailyRate())
                .maxKilometersDriven(apiFilter.maxKilometersDriven())
                .categories(apiFilter.categories())
                .makes(apiFilter.makes())
                .models(apiFilter.models())
                .colors(apiFilter.colors());
    }
}
