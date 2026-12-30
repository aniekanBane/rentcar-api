package com.rentcar.features.inventory.services;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class InventoryErrorCode {

    public static final String VEHICLE_NOT_FOUND = "inventory.vehicle_not_found";
    public static final String VIN_CONFLICT = "inventory.vin_conflict";
    public static final String REGISTRATION_NUMBER_CONFLICT = "inventory.registration_number_conflict";
    public static final String PARKING_LOCATION_CONFLICT = "inventory.parking_location_conflict";
    public static final String MULTIPLE_FEATURED_IMAGES = "inventory.multiple_featured_images";
    public static final String INVALID_IMAGE_COUNT = "inventory.invalid_image_count";
    public static final String AGENCY_NOT_FOUND = "inventory.agency_not_found";
}
