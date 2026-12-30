package com.rentcar.features.inventory.models;

import java.util.List;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import lombok.Builder;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;

@Builder(toBuilder = true)
public record VehicleListFilter(
        VehicleSortBy sortBy,
        @Nullable String search,
        @Nullable Integer minYear,
        @Nullable Integer maxYear,
        @Nullable Integer minDailyRate,
        @Nullable Integer maxDailyRate,
        @Nullable Integer maxKilometersDriven,
        @Nullable List<VehicleCategory> categories,
        @Nullable List<VehicleStatus> statuses,
        @Nullable List<String> makes,
        @Nullable List<String> models,
        @Nullable List<String> colors,
        @Nullable List<UUID> agencies) {

    public VehicleListFilter(VehicleSortBy sortBy) {
        this(sortBy, null, null, null, null, null, null, null, null, null, null, null, null);
    }

    public VehicleListFilter() {
        this(VehicleSortBy.DEFAULT);
    }
}
