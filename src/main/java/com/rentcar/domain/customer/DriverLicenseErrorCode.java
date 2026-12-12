package com.rentcar.domain.customer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DriverLicenseErrorCode {

    public static final String INVALID_NUMBER = "driver_license.invalid_number";
    public static final String INVALID_EXPIRY = "driver_license.invalid_expiry";
}
