package com.rentcar.features.inventory.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;

public record ViewVehicleResponse(
        UUID vehicleId,
        String make,
        String model,
        String color,
        int year,
        VehicleCategory category,
        BigDecimal dailyBaseRate,
        @Nullable Double kilometersDriven,
        @Nullable AgencyDetail agency,
        @Nullable String featuredImageLocation,
        List<VehicleImageDetail> images) {}
