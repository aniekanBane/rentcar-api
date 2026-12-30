package com.rentcar.features.inventory.api;

import java.math.BigDecimal;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;

/** Represents a summary view of a vehicle in the management list. */
public record VehicleListSummary(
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
        @Nullable String featuredImageLocation,
        @Nullable UUID agencyId,
        @Nullable String agencyName) {}
