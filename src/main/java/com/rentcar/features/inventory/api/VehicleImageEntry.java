package com.rentcar.features.inventory.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

import lombok.Builder;

import com.rentcar.domain.inventory.VehicleImage;

/** Represents an entry for an image in a request. */
@Builder(toBuilder = true)
public record VehicleImageEntry(
        boolean isPrimary,

        @NotNull @Size(max = VehicleImage.LOCATION_MAX_LENGTH) String location,

        @Nullable @Size(max = VehicleImage.ALT_TEXT_MAX_LENGTH) String altText) {}
