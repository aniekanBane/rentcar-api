package com.rentcar.domain.shared;

import java.util.Locale;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.exceptions.DomainException;
import com.rentcar.utils.StringUtil;

/** Represents a physical address. */
@Embeddable
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EqualsAndHashCode
public class Address {

    public static final int COUNTRY_LENGTH = 2;
    public static final int CITY_MAX_LENGTH = 64;
    public static final int LINE_MAX_LENGTH = 255;
    public static final int POSTAL_CODE_MAX_LENGTH = 20;
    public static final int STATE_OR_PROVINCE_MAX_LENGTH = 64;
    private static final Set<String> ISO_COUNTRIES = Locale.getISOCountries(Locale.IsoCountryCode.PART1_ALPHA2);

    @Column(name = "address_country", nullable = false, length = COUNTRY_LENGTH)
    private String country;

    @Column(name = "address_city", nullable = false, length = CITY_MAX_LENGTH)
    private String city;

    @Column(name = "address_line", nullable = false, length = LINE_MAX_LENGTH)
    private String line;

    @Column(name = "address_postal_code", length = POSTAL_CODE_MAX_LENGTH)
    private @Nullable String postalCode;

    @Column(name = "address_state_or_province", length = STATE_OR_PROVINCE_MAX_LENGTH)
    private @Nullable String stateOrProvince;

    /**
     * Constructs an {@link Address} instance after validating and normalizing the inputs.
     *
     * @param country the country code (ISO 3166-1 alpha-2)
     * @param city the city name
     * @param line the street address line
     * @param postalCode the postal code (optional)
     * @param stateOrProvince the state or province (optional)
     * @throws DomainException if any of the parameters are invalid according to the validation rules defined in the
     *     class.
     */
    public Address(
            String country, String city, String line, @Nullable String postalCode, @Nullable String stateOrProvince) {
        this.country = validateCountry(country);
        this.city = validateCity(city);
        this.line = validateLine(line);
        this.postalCode = validatePostalCode(postalCode);
        this.stateOrProvince = validateStateOrProvince(stateOrProvince);
    }

    /**
     * Returns a string representation of the address in the format: "line, city postalCode, stateOrProvince, country".
     *
     * @return a string representation of the address
     * @implNote Optional fields ({@link #postalCode} and {@link #stateOrProvince}) are included only if they are not
     *     null or blank.
     */
    @Override
    public String toString() {
        var sb = new StringBuilder();
        sb.append(this.line);
        sb.append(", ").append(this.city);

        if (!StringUtil.isNullOrBlank(this.postalCode)) {
            sb.append(" ").append(this.postalCode);
        }

        if (!StringUtil.isNullOrBlank(this.stateOrProvince)) {
            sb.append(", ").append(this.stateOrProvince);
        }

        sb.append(", ").append(this.country);

        return sb.toString();
    }

    private static String validateCountry(String country) {
        final String normalized = country == null ? null : country.trim().toUpperCase(Locale.ROOT);
        final String paramName = "Address country";

        DomainAssert.notEmpty(normalized, AddressErrorCode.INVALID_COUNTRY, paramName, null);
        DomainAssert.hasExactLength(normalized, COUNTRY_LENGTH, AddressErrorCode.INVALID_COUNTRY, paramName, null);
        DomainAssert.condition(
                ISO_COUNTRIES.contains(normalized),
                AddressErrorCode.INVALID_COUNTRY,
                paramName + " must be a valid ISO 3166-1 alpha-2 country code.");

        return normalized;
    }

    private static String validateCity(String city) {
        final String normalized = city == null ? null : city.trim();
        final String paramName = "Address city";

        DomainAssert.notEmpty(normalized, AddressErrorCode.INVALID_CITY, paramName, null);
        DomainAssert.hasMaxLength(normalized, CITY_MAX_LENGTH, AddressErrorCode.INVALID_CITY, paramName, null);

        return normalized;
    }

    private static String validateLine(String line) {
        final String normalized = line == null ? null : line.trim();
        final String paramName = "Address line";

        DomainAssert.notEmpty(normalized, AddressErrorCode.INVALID_LINE, paramName, null);
        DomainAssert.hasMaxLength(normalized, LINE_MAX_LENGTH, AddressErrorCode.INVALID_LINE, paramName, null);

        return normalized;
    }

    private static @Nullable String validatePostalCode(@Nullable String postalCode) {
        return validateOptionalText(
                postalCode, POSTAL_CODE_MAX_LENGTH, AddressErrorCode.INVALID_POSTAL_CODE, "Address postal code");
    }

    private static @Nullable String validateStateOrProvince(@Nullable String stateOrProvince) {
        return validateOptionalText(
                stateOrProvince,
                STATE_OR_PROVINCE_MAX_LENGTH,
                AddressErrorCode.INVALID_STATE_OR_PROVINCE,
                "Address state or province");
    }

    private static @Nullable String validateOptionalText(
            @Nullable String value, int maxLength, String errorCode, String paramName) {
        if (StringUtil.isNullOrBlank(value)) {
            return null;
        }

        var trimmedValue = value.trim();
        DomainAssert.hasMaxLength(trimmedValue, maxLength, errorCode, paramName, null);

        return trimmedValue;
    }
}
