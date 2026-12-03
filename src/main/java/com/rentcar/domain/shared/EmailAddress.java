package com.rentcar.domain.shared;

import java.util.Locale;
import java.util.regex.Pattern;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.rentcar.utils.StringUtil;

/**
 * Represents a valid email address.
 *
 * @param value the email address value
 */
public record EmailAddress(String value) {

    /** Maximum allowed character length for an email address string ({@value} characters). */
    public static final int MAX_LENGTH = 254;

    /**
     * Regular expression pattern for validating email addresses.
     *
     * <p>Matches the general structure of an email address, including local part, '@' symbol, and domain part.
     */
    public static final String REGEX = "^[a-zA-Z0-9._%+-]{1,64}+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    private static final Pattern PATTERN = Pattern.compile(REGEX);

    public static final String INVALID_ERROR_CODE = "email_address.invalid_value";
    private static final String PARAM_NAME = "Email address";

    /**
     * Constructs an {@link EmailAddress} instance after normalizing and validating {@code value}.
     *
     * @param value the email address string value
     * @throws DomainException if the email address is not valid
     */
    public EmailAddress {
        DomainAssert.notEmpty(value, INVALID_ERROR_CODE, PARAM_NAME, null);

        var normalizedValue = normalizeValue(value);
        DomainAssert.hasMaxLength(normalizedValue, MAX_LENGTH, INVALID_ERROR_CODE, PARAM_NAME, null);
        DomainAssert.condition(
                PATTERN.matcher(normalizedValue).matches(),
                INVALID_ERROR_CODE,
                normalizedValue + " is not a valid email address.");

        value = normalizedValue;
    }

    /**
     * Checks if the provided raw string is a valid email address.
     *
     * @param raw the raw string to check
     * @return {@code true} if the string is a valid email address, {@code false} otherwise
     */
    public static boolean isValid(String raw) {
        if (StringUtil.isNullOrBlank(raw)) {
            return false;
        }

        var normalizedValue = normalizeValue(raw);

        return (normalizedValue.length() <= MAX_LENGTH)
                && PATTERN.matcher(normalizedValue).matches();
    }

    /**
     * Returns the string representation of the email address.
     *
     * @return the email address string
     */
    @Override
    public String toString() {
        return this.value;
    }

    private static String normalizeValue(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }
}

@Converter(autoApply = true)
class EmailAddressConverter implements AttributeConverter<EmailAddress, String> {

    @Override
    public String convertToDatabaseColumn(EmailAddress emailAddress) {
        return emailAddress == null ? null : emailAddress.value();
    }

    @Override
    public EmailAddress convertToEntityAttribute(String dbData) {
        return dbData == null ? null : new EmailAddress(dbData);
    }
}
