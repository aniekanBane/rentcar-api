package com.rentcar.domain.inventory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VehicleErrorCode {

    public static final String INVALID_VIN = "vehicles.invalid_vin";
    public static final String INVALID_REGISTRATION_NUMBER = "vehicles.invalid_registration_number";
    public static final String INVALID_MAKE = "vehicles.invalid_make";
    public static final String INVALID_MODEL = "vehicles.invalid_model";
    public static final String INVALID_COLOR = "vehicles.invalid_color";
    public static final String INVALID_YEAR = "vehicles.invalid_year";
    public static final String INVALID_CATEGORY = "vehicles.invalid_category";
    public static final String INVALID_DAILY_BASE_RATE = "vehicles.invalid_daily_base_rate";
    public static final String INVALID_STATUS = "vehicles.invalid_status";
    public static final String INVALID_STATUS_TRANSITION = "vehicles.invalid_status_transition";
    public static final String INVALID_KILOMETERS_DRIVEN = "vehicles.invalid_kilometers_driven";
    public static final String INVALID_REMAINING_FUEL = "vehicles.invalid_remaining_fuel";
    public static final String INVALID_PARKING_LOCATION = "vehicles.invalid_parking_location";
    public static final String INVALID_IMAGE = "vehicles.image.invalid";
    public static final String IMAGE_NOT_FOUND = "vehicles.image.not_found";
    public static final String IMAGES_LIMIT_EXCEEDED = "vehicles.images.limit_exceeded";
    public static final String INVALID_MAINTENANCE_RECORD_ID = "vehicles.maintenance_record.invalid_id";
    public static final String MAINTENANCE_RECORD_NOT_FOUND = "vehicles.maintenance_record.not_found";
    public static final String MAINTENANCE_RECORD_CONFLICT = "vehicles.maintenance_record.conflict";
}
