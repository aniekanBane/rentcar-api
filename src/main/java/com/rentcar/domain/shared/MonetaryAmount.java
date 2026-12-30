package com.rentcar.domain.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import com.rentcar.domain.shared.exceptions.DomainException;

/**
 * Represents a monetary amount.
 *
 * @param value the monetary amount decimal value
 * @apiNote Permits negative, zero, and positive values.
 * @implNote The {@code value} is normalized using {@link RoundingMode#HALF_EVEN} (banker's rounding) to a scale of
 *     {@value #SCALE}.
 */
public record MonetaryAmount(BigDecimal value) implements Comparable<MonetaryAmount> {

    /** Maximum number of digits in the decimal amount ({@value} digits). */
    public static final int PRECISION = 10;

    /** Fixed number of decimal places in the decimal amount ({@value} d.p). */
    public static final int SCALE = 2;

    public static final String INVALID_ERROR_CODE = "monetary_amount.invalid_value";
    private static final String PARAM_NAME = "Monetary amount";

    /** Represents a monetary amount of zero {@code 0.00}. */
    public static final MonetaryAmount ZERO = new MonetaryAmount(BigDecimal.ZERO);

    /**
     * Constructs a {@link MonetaryAmount} instance after normalizing and validating {@code value}.
     *
     * @param value the monetary amount decimal value
     * @throws DomainException if {@code value} is not {@code null}
     */
    public MonetaryAmount {
        DomainAssert.notNull(value, INVALID_ERROR_CODE, PARAM_NAME, null);
        value = normalizeValue(value);
    }

    /**
     * Creates a {@link MonetaryAmount} instance from a {@code double} value.
     *
     * @param value the monetary amount decimal value
     * @return a new {@link MonetaryAmount} instance
     */
    public static MonetaryAmount valueOf(double value) {
        return new MonetaryAmount(BigDecimal.valueOf(value));
    }

    /**
     * Creates a {@link MonetaryAmount} instance from a {@code long} value.
     *
     * @param value the monetary amount decimal value
     * @return a new {@link MonetaryAmount} instance
     */
    public static MonetaryAmount valueOf(long value) {
        return new MonetaryAmount(BigDecimal.valueOf(value));
    }

    /**
     * Compares this monetary numerically with {@code other}.
     *
     * @param other the monetary amount to compare against
     * @return a negative integer, zero, or a positive integer as this monetary amount is less than, equal to, or
     *     greater than the specified {@code other} monetary amount
     */
    @Override
    public int compareTo(MonetaryAmount other) {
        return this.value.compareTo(other.value);
    }

    /**
     * Adds the specified {@code other} monetary amount to this monetary amount.
     *
     * @param other the monetary amount to add
     * @return a new {@link MonetaryAmount} representing the sum of {@code this} and {@code other}
     */
    public MonetaryAmount add(MonetaryAmount other) {
        return new MonetaryAmount(this.value.add(other.value));
    }

    /**
     * Subtracts the specified {@code other} monetary amount from this monetary amount.
     *
     * @param other the monetary amount to subtract
     * @return a new {@link MonetaryAmount} representing the difference between {@code this} and {@code other}
     */
    public MonetaryAmount subtract(MonetaryAmount other) {
        return new MonetaryAmount(this.value.subtract(other.value));
    }

    /**
     * Returns the string representation of the monetary amount.
     *
     * @return the formatted decimal string.
     */
    @Override
    public String toString() {
        return value.toString();
    }

    private static BigDecimal normalizeValue(BigDecimal value) {
        return value.setScale(SCALE, RoundingMode.HALF_EVEN);
    }
}

@Converter(autoApply = true)
class MonetaryAmountConverter implements AttributeConverter<MonetaryAmount, BigDecimal> {

    @Override
    public BigDecimal convertToDatabaseColumn(MonetaryAmount monetaryAmount) {
        return monetaryAmount == null ? null : monetaryAmount.value();
    }

    @Override
    public MonetaryAmount convertToEntityAttribute(BigDecimal dbData) {
        return dbData == null ? null : new MonetaryAmount(dbData);
    }
}
