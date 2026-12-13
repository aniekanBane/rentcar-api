package com.rentcar.application.services.inventory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.inventory.Vehicle;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class InventoryMapper {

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
