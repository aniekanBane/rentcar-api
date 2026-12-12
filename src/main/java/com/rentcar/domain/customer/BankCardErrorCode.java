package com.rentcar.domain.customer;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BankCardErrorCode {

    public static final String INVALID_TOKEN = "bank_card.invalid_token";
    public static final String INVALID_LAST4 = "bank_card.invalid_last4";
    public static final String INVALID_TYPE = "bank_card.invalid_type";
    public static final String INVALID_EXPIRY = "bank_card.invalid_expiry";
}
