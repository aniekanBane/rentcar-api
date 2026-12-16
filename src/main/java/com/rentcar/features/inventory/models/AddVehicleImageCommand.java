package com.rentcar.features.inventory.models;

import org.jspecify.annotations.Nullable;

import lombok.Builder;

/** Represents a command object for adding a vehicle image. */
@Builder(toBuilder = true)
public record AddVehicleImageCommand(
        boolean isPrimary, String location, @Nullable String altText) {}
