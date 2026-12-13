package com.rentcar.domain.inventory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VehicleConstraint {

    public static final int VIN_LENGTH = 17;
    public static final String VIN_REGEX = "^[A-HJ-NPR-Z0-9]{17}$";
    public static final int REG_NUM_MAX_LENGTH = 9;
    public static final int MAKE_MAX_LENGTH = 64;
    public static final int MODEL_MAX_LENGTH = 64;
    public static final int COLOR_MAX_LENGTH = 32;
    public static final int YEAR_MIN_VALUE = 1886;
    public static final int PARKING_LOCATION_MAX_LENGTH = 6;
    public static final int IMAGES_MAX_COUNT = 8;
    public static final int IMAGES_MIN_COUNT = 1;
}
