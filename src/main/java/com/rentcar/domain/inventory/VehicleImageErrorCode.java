package com.rentcar.domain.inventory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VehicleImageErrorCode {

    public static final String INVALID_LOCATION = "vehicle.image.invalid_location";
    public static final String INVALID_ALT_TEXT = "vehicle.image.invalid_alt_text";
}
