package com.rentcar.features.inventory.api;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;

public record VehicleResponse(
        UUID vehicleId,
        String vin,
        String registrationNumber,
        String make,
        String model,
        String color,
        int year,
        VehicleCategory category,
        BigDecimal dailyBaseRate,
        VehicleStatus status,
        @Nullable Double kilometersDriven,
        @Nullable Double remainingFuel,
        @Nullable String parkingLocation,
        @Nullable UUID agencyId,
        @Nullable String agencyName,
        @Nullable String featuredImageLocation,
        List<VehicleImageDetail> images,
        Instant createdAt,
        Instant lastModifiedAt) {}
