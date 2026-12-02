package com.rentcar.domain.shared;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PersonErrorCode {
    public static final String INVALID_NAME = "person.invalid_name";
    public static final String INVALID_DATE_OF_BIRTH = "person.invalid_date_of_birth";
}
