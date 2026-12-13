package com.rentcar.application.services.inventory;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleImage;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.MonetaryAmount;

public record VehicleDetailDto(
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
        @Nullable UUID agencyId,
        @Nullable String agencyName,
        @Nullable String featuredImageLocation,
        List<VehicleImage> images,
        Instant createdAt,
        Instant lastModifiedAt) {}
