package com.rentcar.features.inventory.models;

import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import lombok.Builder;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.shared.MonetaryAmount;

/** Represents a command to register a new {@link Vehicle}. */
@Builder(toBuilder = true)
public record RegisterVehicleCommand(
        String vin,
        String registrationNumber,
        String make,
        String model,
        String color,
        int year,
        VehicleCategory category,
        MonetaryAmount dailyRate,
        @Nullable Double kilometersDriven,
        @Nullable Double remainingFuel,
        @Nullable String parkingLocation,
        @Nullable UUID agencyId,
        List<AddVehicleImageCommand> images) {

    public RegisterVehicleCommand {
        images = images == null ? List.of() : List.copyOf(images);
    }
}
