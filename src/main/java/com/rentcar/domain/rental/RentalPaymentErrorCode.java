package com.rentcar.domain.rental;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RentalPaymentErrorCode {

    public static final String INVALID_TRANSACTION_REFERENCE = "payments.invalid_transaction_reference";
    public static final String INVALID_CONTRACT = "payments.invalid_contract";
    public static final String INVALID_AMOUNT = "payments.invalid_amount";
    public static final String INVALID_PAYMENT_DATE = "payments.invalid_payment_date";
    public static final String INVALID_STATUS = "payments.invalid_status";
    public static final String INVALID_STATUS_TRANSITION = "payments.invalid_status_transition";
}
