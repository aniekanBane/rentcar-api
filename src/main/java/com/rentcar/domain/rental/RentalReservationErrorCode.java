package com.rentcar.domain.rental;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RentalReservationErrorCode {
    public static final String INVALID_RENTAL_PACKAGE = "reservations.invalid_rental_package";
    public static final String INVALID_STATUS = "reservations.invalid_status";
    public static final String INVALID_CUSTOMER = "reservations.invalid_customer";
    public static final String INVALID_VEHICLE = "reservations.invalid_vehicle";
    public static final String CONTRACT_CONFLICT = "reservations.contract_conflict";
    public static final String INVALID_RENTAL_START_DATE = "reservations.invalid_rental_start_date";
    public static final String INVALID_RENTAL_END_DATE = "reservations.invalid_rental_end_date";
}
