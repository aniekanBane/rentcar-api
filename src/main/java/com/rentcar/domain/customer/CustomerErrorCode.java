package com.rentcar.domain.customer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CustomerErrorCode {

    public static final String INVALID_EMAIL_ADDRESS = "customers.invalid_email_address";
    public static final String INVALID_PHONE_NUMBER = "customers.invalid_phone_number";
    public static final String INVALID_DRIVER_LICENSE = "customers.invalid_driver_license";
    public static final String INVALID_ADDRESS = "customers.invalid_address";
    public static final String INVALID_AVATAR_LOCATION = "customers.invalid_avatar_location";
}
