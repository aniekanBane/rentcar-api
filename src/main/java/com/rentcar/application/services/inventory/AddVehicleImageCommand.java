package com.rentcar.application.services.inventory;

import org.jspecify.annotations.Nullable;

/** Represents a command object for adding a vehicle image. */
public record AddVehicleImageCommand(
        boolean isPrimary, String location, @Nullable String altText) {}
