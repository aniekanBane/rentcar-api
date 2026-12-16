package com.rentcar.features.inventory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.api.RegisterVehicleRequest;
import com.rentcar.features.inventory.api.VehicleImageEntry;
import com.rentcar.features.inventory.models.AddVehicleImageCommand;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;
import com.rentcar.features.inventory.models.VehicleDetailDto;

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
}
