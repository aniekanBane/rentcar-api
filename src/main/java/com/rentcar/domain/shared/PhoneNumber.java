package com.rentcar.domain.shared;

import java.util.Optional;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber;

import com.rentcar.domain.shared.exceptions.DomainException;
import com.rentcar.utils.StringUtil;

/**
 * Represents a valid phone number normalized to E.164 format.
 *
 * <p>Uses {@value #DEFAULT_REGION} (France) as the default region when parsing, so non-French phone numbers must
 * explicitly include the country calling code.
 *
 * @param value the phone number value
 * @see <a href="https://en.wikipedia.org/wiki/E.164">ITU-T E.164</a>
 * @implNote Validation and formatting are delegated to Google's {@code libphonenumber} library.
 */
public record PhoneNumber(String value) {

    /**
     * Maximum allowed character length for a phone number string ({@value} characters).
     *
     * <p>Allows headroom to accommodate international phone numbers with country codes and formatting (spaces, dashes,
     * etc.).
     */
    public static final int MAX_LENGTH = 25;

    /**
     * Default ISO 3166 alpha-2 region code ({@value}) used when parsing phone numbers without an explicit country
     * calling code.
     */
    public static final String DEFAULT_REGION = "FR";

    public static final String INVALID_ERROR_CODE = "phone_number.invalid_value";
    private static final String PARAM_NAME = "Phone number";
    private static final PhoneNumberUtil PHONE_NUMBER_UTIL = PhoneNumberUtil.getInstance();

    /**
     * Constructs a {@link PhoneNumber} instance after normalizing and validating {@code value}.
     *
     * @param value the phone number string value
     * @throws DomainException if the phone number is not valid
     */
    public PhoneNumber {
        DomainAssert.notEmpty(value, INVALID_ERROR_CODE, PARAM_NAME, null);

        var trimmedValue = value.trim();
        DomainAssert.hasMaxLength(trimmedValue, MAX_LENGTH, INVALID_ERROR_CODE, PARAM_NAME, null);

        var parsedNumber = parseValue(trimmedValue);
        DomainAssert.condition(
                parsedNumber.isPresent() && PHONE_NUMBER_UTIL.isValidNumber(parsedNumber.get()),
                INVALID_ERROR_CODE,
                trimmedValue + " is not a valid phone number.");

        value = PHONE_NUMBER_UTIL.format(parsedNumber.get(), PhoneNumberUtil.PhoneNumberFormat.E164);
    }

    /**
     * Creates a new {@link PhoneNumber} instance from the provided value.
     *
     * @param value the phone number string value
     * @return a new {@link PhoneNumber} instance
     * @throws DomainException if the phone number is not valid
     */
    public static PhoneNumber of(String value) {
        return new PhoneNumber(value);
    }

    /**
     * Checks if the provided raw phone number string represents a valid phone number.
     *
     * @param raw the raw phone number string to check.
     * @return {@code true} if the phone number is valid, {@code false} otherwise
     */
    public static boolean isValid(String raw) {
        if (StringUtil.isNullOrBlank(raw)) {
            return false;
        }

        var trimmedRaw = raw.trim();

        return trimmedRaw.length() <= MAX_LENGTH
                && parseValue(trimmedRaw).map(PHONE_NUMBER_UTIL::isValidNumber).orElse(false);
    }

    /**
     * Returns the E.164-formatted phone number string.
     *
     * @return the normalized E.164 phone number
     * @see <a href="https://en.wikipedia.org/wiki/E.164">ITU-T E.164</a>
     */
    @Override
    public String toString() {
        return this.value;
    }

    private static Optional<Phonenumber.PhoneNumber> parseValue(String value) {
        try {
            var parsedNumber = PHONE_NUMBER_UTIL.parse(value, DEFAULT_REGION);
            return Optional.of(parsedNumber);
        } catch (NumberParseException _) {
            return Optional.empty();
        }
    }
}

@Converter(autoApply = true)
class PhoneNumberConverter implements AttributeConverter<PhoneNumber, String> {

    @Override
    public String convertToDatabaseColumn(PhoneNumber attribute) {
        return attribute == null ? null : attribute.value();
    }

    @Override
    public PhoneNumber convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new PhoneNumber(dbData);
    }
}
