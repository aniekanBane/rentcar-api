package com.rentcar.features.inventory.api;

import java.util.List;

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
@Builder(toBuilder = true)
public record SearchVehiclesQuery(
        @Nullable VehicleSortBy sortBy,

        @Nullable @Size(max = VehicleFilterQuery.SEARCH_MAX_LENGTH) String search,

        @Nullable @Min(VehicleConstraint.YEAR_MIN_VALUE) @CurrentYear(offset = 1)
        Integer maxYear,

        @Nullable @Min(VehicleConstraint.YEAR_MIN_VALUE) @CurrentYear
        Integer minYear,

        @Nullable @Positive Integer maxDailyRate,
        @Nullable @Positive Integer minDailyRate,
        @Nullable @PositiveOrZero Integer maxKilometersDriven,

        // spotless:off
        @Nullable @Size(max = VehicleFilterQuery.CATEGORIES_MAX_SIZE) 
        List<@NotNull VehicleCategory> categories,

        @Nullable @Size(max = VehicleFilterQuery.MAKES_MAX_SIZE) 
        List<@NotBlank @Size(max = VehicleConstraint.MAKE_MAX_LENGTH) String> makes,

        @Nullable @Size(max = VehicleFilterQuery.MODELS_MAX_SIZE) 
        List<@NotBlank @Size(max = VehicleConstraint.MODEL_MAX_LENGTH) String> models,

        @Nullable @Size(max = VehicleFilterQuery.COLORS_MAX_SIZE) 
        List<@NotBlank @Size(max = VehicleConstraint.COLOR_MAX_LENGTH) String> colors)
        // spotless:on
        implements VehicleFilterQuery {

    public SearchVehiclesQuery {
        sortBy = sortBy == null ? VehicleSortBy.DEFAULT : sortBy;
    }
}
