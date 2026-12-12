package com.rentcar.domain.shared;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AddressErrorCode {
    public static final String INVALID_COUNTRY = "address.invalid_country";
    public static final String INVALID_CITY = "address.invalid_city";
    public static final String INVALID_LINE = "address.invalid_line";
    public static final String INVALID_POSTAL_CODE = "address.invalid_postal_code";
    public static final String INVALID_STATE_OR_PROVINCE = "address.invalid_state_or_province";
}
