package com.rentcar.features.inventory.models;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleImage;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.domain.shared.PhoneNumber;

public record VehicleDto(
        UUID vehicleId,
        String vin,
        String registrationNumber,
        String make,
        String model,
        String color,
        int year,
        VehicleCategory category,
        MonetaryAmount dailyBaseRate,
        VehicleStatus status,
        @Nullable Double kilometersDriven,
        @Nullable Double remainingFuel,
        @Nullable String parkingLocation,
        @Nullable AgencyInfo agency,
        @Nullable String featuredImageLocation,
        List<VehicleImage> images,
        Instant createdAt,
        Instant lastModifiedAt) {

    public record AgencyInfo(UUID id, String name, Address address, PhoneNumber contactNumber) {}
}
