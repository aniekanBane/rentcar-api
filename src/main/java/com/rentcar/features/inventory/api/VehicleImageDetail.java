package com.rentcar.features.inventory.api;

import org.jspecify.annotations.Nullable;

/** Represents the details of a vehicle image. */
public record VehicleImageDetail(String location, @Nullable String altText) {}
