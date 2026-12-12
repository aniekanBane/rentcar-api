package com.rentcar.domain.shared;

import java.math.BigDecimal;
import java.math.BigInteger;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.exceptions.DomainException;
import com.rentcar.utils.StringUtil;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DomainAssert {

    /**
     * Asserts that a condition is true. If not, throws a {@link DomainException} with the provided error code and
     * message.
     *
     * @throws DomainException if {@code condition} is {@code false}
     */
    public static void condition(boolean condition, String errorCode, String message) {
        if (!condition) {
            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that an object is not null. If it is null, throws a {@link DomainException} with the provided error code
     * and message.
     *
     * @throws DomainException if the object is null
     */
    public static void notNull(@Nullable Object object, String errorCode, String paramName, @Nullable String message) {
        if (object == null) {
            message = message != null ? message : paramName + " must not be null.";
            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a string is not null or empty. If it is null or empty, throws a {@link DomainException} with the
     * provided error code and message.
     *
     * @throws DomainException if the string is null or empty
     */
    public static void notEmpty(@Nullable String value, String errorCode, String paramName, @Nullable String message) {
        if (StringUtil.isNullOrBlank(value)) {
            message = message != null ? message : paramName + " must not be empty.";
            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a string has the exact specified length. If it does not, throws a {@link DomainException} with the
     * provided error code and message.
     *
     * @throws DomainException if the string does not have the exact specified length
     */
    public static void hasExactLength(
            String value, int exactLength, String errorCode, String paramName, @Nullable String message) {
        if (value != null && value.length() != exactLength) {
            message = message != null
                    ? message
                    : String.format(
                            "%s must be exactly %d characters; was: %d.", paramName, exactLength, value.length());

            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a string has a maximum length. If it exceeds the maximum length, throws a {@link DomainException}
     * with the provided error code and message.
     *
     * @throws DomainException if the string exceeds the maximum length
     */
    public static void hasMaxLength(
            String value, int maxLength, String errorCode, String paramName, @Nullable String message) {
        if (value != null && value.length() > maxLength) {
            message = message != null
                    ? message
                    : String.format("%s must not exceed %d characters; was: %d.", paramName, maxLength, value.length());

            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a string has a minimum length. If it is shorter than the minimum length, throws a
     * {@link DomainException} with the provided error code and message.
     *
     * @throws DomainException if the string is shorter than the minimum length
     */
    public static void hasMinLength(
            String value, int minLength, String errorCode, String paramName, @Nullable String message) {
        if (value != null && value.length() < minLength) {
            message = message != null
                    ? message
                    : String.format(
                            "%s must be at least %d characters; was: %d.", paramName, minLength, value.length());

            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a value is within a specified range. If it is not, throws a {@link DomainException} with the
     * provided error code and message.
     *
     * @throws DomainException if the value is not within the specified range
     */
    public static <T extends Comparable<? super T>> void inRange(
            @Nullable T value, T min, T max, String errorCode, String paramName, @Nullable String message) {
        if (value != null && (value.compareTo(min) < 0 || value.compareTo(max) > 0)) {
            message = message != null
                    ? message
                    : String.format("%s must be in the range [%s, %s]; was: %s.", paramName, min, max, value);

            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a value is greater than or equal to another value. If it is not, throws a {@link DomainException}
     * with the provided error code and message.
     *
     * @throws DomainException if the value is not greater than or equal to the expected value
     */
    public static <T extends Comparable<? super T>> void greaterThanOrEquals(
            @Nullable T value, T expected, String errorCode, String paramName, @Nullable String message) {
        if (value != null && value.compareTo(expected) < 0) {
            message = message != null
                    ? message
                    : String.format("%s must be greater than or equal to %s; was: %s.", paramName, expected, value);

            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a value is less than or equal to another value. If it is not, throws a {@link DomainException} with
     * the provided error code and message.
     *
     * @throws DomainException if the value is not less than or equal to the expected value
     */
    public static <T extends Comparable<? super T>> void lessThanOrEquals(
            @Nullable T value, T expected, String errorCode, String paramName, @Nullable String message) {
        if (value != null && value.compareTo(expected) > 0) {
            message = message != null
                    ? message
                    : String.format("%s must be less than or equal to %s; was: %s.", paramName, expected, value);
            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a number is non-negative (>= 0). If it is negative, throws a {@link DomainException} with the
     * provided error code and message.
     *
     * @throws DomainException if the number is negative
     */
    public static void nonNegative(Number value, String errorCode, String paramName, @Nullable String message) {
        if (value != null && !isNonNegative(value)) {
            message = message != null
                    ? message
                    : String.format("%s must be a non-negative number; was: %s.", paramName, value.toString());

            throw new DomainException(errorCode, message);
        }
    }

    /**
     * Asserts that a number is positive (> 0). If it is not, throws a {@link DomainException} with the provided error
     * code and message.
     *
     * @throws DomainException if the number is not positive
     */
    public static void positive(Number value, String errorCode, String paramName, @Nullable String message) {
        if (value != null && !isPositive(value)) {
            message = message != null
                    ? message
                    : String.format("%s must be a positive number; was: %s.", paramName, value.toString());

            throw new DomainException(errorCode, message);
        }
    }

    private static boolean isNonNegative(Number value) {
        return switch (value) {
            case BigDecimal bd -> bd.signum() >= 0;
            case BigInteger bi -> bi.signum() >= 0;
            case Double d -> Double.isFinite(d) && d >= 0;
            case Float f -> Float.isFinite(f) && f >= 0;
            case Byte _, Short _, Integer _, Long _ -> value.longValue() >= 0;
            default -> Double.isFinite(value.doubleValue()) && value.doubleValue() >= 0;
        };
    }

    private static boolean isPositive(Number value) {
        return switch (value) {
            case BigDecimal bd -> bd.signum() > 0;
            case BigInteger bi -> bi.signum() > 0;
            case Double d -> Double.isFinite(d) && d > 0;
            case Float f -> Float.isFinite(f) && f > 0;
            case Byte _, Short _, Integer _, Long _ -> value.longValue() > 0;
            default -> Double.isFinite(value.doubleValue()) && value.doubleValue() > 0;
        };
    }
}
