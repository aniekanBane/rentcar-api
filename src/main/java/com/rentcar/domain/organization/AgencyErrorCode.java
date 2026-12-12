package com.rentcar.domain.organization;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AgencyErrorCode {

    public static final String INVALID_NAME = "agencies.invalid_name";
    public static final String INVALID_CONTACT_NUMBER = "agencies.invalid_contact_number";
    public static final String INVALID_ADDRESS = "agencies.invalid_address";
    public static final String INVALID_EMPLOYEE_REFERENCE = "agencies.invalid_employee_reference";
    public static final String INVALID_VEHICLE_REFERENCE = "agencies.invalid_vehicle_reference";
}
