package com.rentcar.domain.customer;

import java.time.YearMonth;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.exceptions.DomainException;

/** Represents a driver's license for a {@link Customer}. */
@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DriverLicense {

    public static final int NUMBER_MAX_LENGTH = 24;

    @Column(name = "license_number", nullable = false, length = NUMBER_MAX_LENGTH)
    private String number;

    @Column(name = "license_expiry", nullable = false, length = 7)
    private YearMonth expiry;

    /**
     * Constructs a {@link DriverLicense} instance after validating and normalizing the inputs.
     *
     * @param number the driver's license number
     * @param expiry the expiration year and month
     * @throws DomainException if any of the parameters are invalid
     */
    public DriverLicense(String number, YearMonth expiry) {
        this.number = validateNumber(number);
        this.expiry = validateExpiry(expiry);
    }

    /**
     * Checks whether this driver's license is valid (not expired) at the given month.
     *
     * @param currentMonth the reference year-month to check against
     * @return {@code true} if {@code expiry} is equal to or after {@code currentMonth}, {@code false} otherwise
     */
    public boolean isValidAt(YearMonth currentMonth) {
        DomainAssert.notNull(currentMonth, DriverLicenseErrorCode.INVALID_EXPIRY, "Reference month", null);
        return !this.expiry.isBefore(currentMonth);
    }

    /**
     * Returns a string representation of this driver's license.
     *
     * @return a string in the format "{number} (exp {expiry})", e.g., "D1234567 (exp 2025-12)"
     */
    @Override
    public String toString() {
        return String.format("%s (exp %s)", this.number, this.expiry);
    }

    private static String validateNumber(String number) {
        final String paramName = "Driver license number";
        var trimmed = number == null ? null : number.trim();

        DomainAssert.notEmpty(trimmed, DriverLicenseErrorCode.INVALID_NUMBER, paramName, null);
        DomainAssert.hasMaxLength(trimmed, NUMBER_MAX_LENGTH, DriverLicenseErrorCode.INVALID_NUMBER, paramName, null);

        return trimmed;
    }

    private static YearMonth validateExpiry(YearMonth expiry) {
        final String paramName = "Driver license expiry";
        DomainAssert.notNull(expiry, DriverLicenseErrorCode.INVALID_EXPIRY, paramName, null);

        return expiry;
    }
}
