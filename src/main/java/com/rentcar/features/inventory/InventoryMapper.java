package com.rentcar.features.inventory;

import java.util.List;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.api.RegisterVehicleRequest;
import com.rentcar.features.inventory.api.SearchVehiclesQuery;
import com.rentcar.features.inventory.api.VehicleImageDetail;
import com.rentcar.features.inventory.api.VehicleImageEntry;
import com.rentcar.features.inventory.api.VehicleResponse;
import com.rentcar.features.inventory.api.VehicleSearchSummary;
import com.rentcar.features.inventory.models.AddVehicleImageCommand;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;
import com.rentcar.features.inventory.models.VehicleDetailDto;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.features.inventory.models.VehicleSummaryView;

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

    public static VehicleDetailDto toVehicleDetailDto(Vehicle vehicle) {
        var agency = vehicle.getAgency();

        return new VehicleDetailDto(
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
                agency != null ? agency.getId() : null,
                agency != null ? agency.getName() : null,
                vehicle.getFeaturedImageLocation(),
                vehicle.getImages(),
                vehicle.getCreatedAt(),
                vehicle.getLastModifiedAt());
    }

    public static VehicleResponse toVehicleResponse(VehicleDetailDto dto) {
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
                dto.agencyId(),
                dto.agencyName(),
                dto.featuredImageLocation(),
                dto.images().stream()
                        .map(image -> new VehicleImageDetail(image.getLocation(), image.getAltText()))
                        .toList(),
                dto.createdAt(),
                dto.lastModifiedAt());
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
                agency != null ? agency.getName() : null);
    }

    public static VehicleListFilter toVehicleListFilter(SearchVehiclesQuery apiFilter) {
        return new VehicleListFilter(
                apiFilter.sortBy(),
                apiFilter.search(),
                apiFilter.minYear(),
                apiFilter.maxYear(),
                apiFilter.minDailyRate(),
                apiFilter.maxDailyRate(),
                apiFilter.maxKilometersDriven(),
                apiFilter.categories(),
                List.of(VehicleStatus.AVAILABLE),
                apiFilter.makes(),
                apiFilter.models(),
                apiFilter.colors(),
                null);
    }
}
