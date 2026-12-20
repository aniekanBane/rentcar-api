package com.rentcar.features.inventory.api;

import java.util.List;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

import lombok.Builder;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleConstraint;
import com.rentcar.features.inventory.models.VehicleSortBy;
import com.rentcar.web.validators.CurrentYear;

/** Represents the query parameters for listing available vehicles. */
@Builder
public record SearchVehiclesQuery(
        @Nullable VehicleSortBy sortBy,
        @Nullable @Size(max = 24) String search,

        @Nullable @Min(VehicleConstraint.YEAR_MIN_VALUE) @CurrentYear(offset = 1)
        Integer maxYear,

        @Nullable @Min(VehicleConstraint.YEAR_MIN_VALUE) @CurrentYear
        Integer minYear,

        @Nullable @Positive Integer maxDailyRate,
        @Nullable @Positive Integer minDailyRate,
        @Nullable @PositiveOrZero Integer maxKilometersDriven,
        @Nullable @Size(max = CATEGORIES_MAX_SIZE) List<@NotNull VehicleCategory> categories,

        @Nullable @Size(max = MAKES_MAX_SIZE) List<@NotBlank @Size(max = VehicleConstraint.MAKE_MAX_LENGTH) String> makes,

        @Nullable @Size(max = MODELS_MAX_SIZE) List<@NotBlank @Size(max = VehicleConstraint.MODEL_MAX_LENGTH) String> models,

        @Nullable @Size(max = COLORS_MAX_SIZE) List<@NotBlank @Size(max = VehicleConstraint.COLOR_MAX_LENGTH) String> colors) {

    public static final int CATEGORIES_MAX_SIZE = 5;
    public static final int MAKES_MAX_SIZE = 10;
    public static final int MODELS_MAX_SIZE = 5;
    public static final int COLORS_MAX_SIZE = 5;

    public SearchVehiclesQuery {
        sortBy = sortBy == null ? VehicleSortBy.DEFAULT : sortBy;
    }

    // spotless:off
    @AssertTrue(message = "minYear must not be greater than maxYear") 
    private boolean isYearRangeValid() {
        return minYear == null || maxYear == null || minYear <= maxYear;
    }

    @AssertTrue(message = "minDailyRate must not be greater than maxDailyRate") 
    private boolean isDailyRateRangeValid() {
        return minDailyRate == null || maxDailyRate == null || minDailyRate <= maxDailyRate;
    }
    // spotless:on
}
