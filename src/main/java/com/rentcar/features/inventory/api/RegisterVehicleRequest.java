package com.rentcar.features.inventory.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

import lombok.Builder;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleConstraint;
import com.rentcar.web.validators.CurrentYear;

/** Represents a request to register a new vehicle. */
@Builder(toBuilder = true)
public record RegisterVehicleRequest(
        @NotBlank @Size(max = VehicleConstraint.VIN_LENGTH) @Pattern(regexp = VehicleConstraint.VIN_REGEX, flags = Pattern.Flag.CASE_INSENSITIVE) String vin,

        @NotBlank @Size(max = VehicleConstraint.REG_NUM_MAX_LENGTH) String registrationNumber,

        @NotBlank @Size(max = VehicleConstraint.MAKE_MAX_LENGTH) String make,

        @NotBlank @Size(max = VehicleConstraint.MODEL_MAX_LENGTH) String model,

        @Min(VehicleConstraint.YEAR_MIN_VALUE) @CurrentYear(offset = 1)
        int year,

        @NotBlank @Size(max = VehicleConstraint.COLOR_MAX_LENGTH) String color,

        @NotNull VehicleCategory category,
        @NotNull @Positive BigDecimal dailyBaseRate,
        @Nullable @PositiveOrZero Double kilometersDriven,
        @Nullable @PositiveOrZero Double remainingFuel,

        @Nullable @Size(max = VehicleConstraint.PARKING_LOCATION_MAX_LENGTH) String parkingLocation,

        @Nullable UUID agencyId,

        @Size(min = VehicleConstraint.IMAGES_MIN_COUNT, max = VehicleConstraint.IMAGES_MAX_COUNT) List<@NotNull @Valid VehicleImageEntry> images) {

    public RegisterVehicleRequest {
        images = images == null ? List.of() : images;
    }
}
