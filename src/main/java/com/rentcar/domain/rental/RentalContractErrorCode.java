package com.rentcar.domain.rental;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RentalContractErrorCode {
    public static final String INVALID_RESERVATION = "contracts.invalid_reservation";
    public static final String INVALID_TOTAL_AMOUNT = "contracts.invalid_total_amount";
    public static final String INVALID_DATE_SIGNED = "contracts.invalid_date_signed";
    public static final String INVALID_PAYMENT = "contracts.invalid_payment";
    public static final String PAYMENT_CONFLICT = "contracts.payment_conflict";
    public static final String INVALID_STATUS = "contracts.invalid_status";
    public static final String UNPAID_BALANCE = "contracts.unpaid_balance";
    public static final String INVALID_RETURN_DATE = "contracts.invalid_return_date";
    public static final String RETURN_CONFLICT = "contracts.return_conflict";
    public static final String VEHICLE_NOT_RETURNED = "contracts.vehicle_not_returned";
}
