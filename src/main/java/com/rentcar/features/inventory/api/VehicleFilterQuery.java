package com.rentcar.features.inventory.api;

import java.util.List;

import jakarta.validation.constraints.AssertTrue;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.features.inventory.models.VehicleSortBy;

/** Shared contract and cross-field range validation for vehicle filter query parameters. */
public interface VehicleFilterQuery {

    int SEARCH_MAX_LENGTH = 24;
    int CATEGORIES_MAX_SIZE = 5;
    int MAKES_MAX_SIZE = 10;
    int MODELS_MAX_SIZE = 5;
    int COLORS_MAX_SIZE = 5;

    @Nullable VehicleSortBy sortBy();

    @Nullable String search();

    @Nullable Integer minYear();

    @Nullable Integer maxYear();

    @Nullable Integer minDailyRate();

    @Nullable Integer maxDailyRate();

    @Nullable Integer maxKilometersDriven();

    @Nullable List<VehicleCategory> categories();

    @Nullable List<String> makes();

    @Nullable List<String> models();

    @Nullable List<String> colors();

    // spotless:off
    @AssertTrue(message = "minYear must not be greater than maxYear") 
    default boolean isYearRangeValid() {
        return minYear() == null || maxYear() == null || minYear() <= maxYear();
    }

    @AssertTrue(message = "minDailyRate must not be greater than maxDailyRate") 
    default boolean isDailyRateRangeValid() {
        return minDailyRate() == null || maxDailyRate() == null || minDailyRate() <= maxDailyRate();
    }
    // spotless:on
}
