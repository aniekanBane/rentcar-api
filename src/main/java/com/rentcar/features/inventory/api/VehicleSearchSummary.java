package com.rentcar.features.inventory.api;

import java.math.BigDecimal;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;

/** Represents a summary view of a vehicle search result. */
public record VehicleSearchSummary(
        UUID vehicleId,
        String make,
        String model,
        String color,
        int year,
        VehicleCategory category,
        BigDecimal dailyBaseRate,
        @Nullable Double kilometersDriven,
        @Nullable String featuredImageLocation,
        @Nullable UUID agencyId,
        @Nullable String agencyName,
        @Nullable String agencyCity) {}
