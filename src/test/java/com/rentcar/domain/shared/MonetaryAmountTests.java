package com.rentcar.domain.shared;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for the {@link MonetaryAmount}. */
class MonetaryAmountTests {

    @Test
    void zeroConstantShouldHaveScaleOfTwo() {
        assertThat(MonetaryAmount.ZERO.value()).isEqualByComparingTo("0.00");
        assertThat(MonetaryAmount.ZERO.value().scale()).isEqualTo(MonetaryAmount.SCALE);
    }

    @Test
    void constructorShouldNormalizeScaleUsingHalfEvenRounding() {
        // Arrange & Act
        var roundedDown = new MonetaryAmount(new BigDecimal("10.125"));
        var roundedUp = new MonetaryAmount(new BigDecimal("10.135"));
        var integerAmount = new MonetaryAmount(new BigDecimal("5"));
        var negativeAmount = new MonetaryAmount(new BigDecimal("-3.4"));

        // Assert
        assertThat(roundedDown.value()).isEqualTo(new BigDecimal("10.12"));
        assertThat(roundedUp.value()).isEqualTo(new BigDecimal("10.14"));
        assertThat(integerAmount.value()).isEqualTo(new BigDecimal("5.00"));
        assertThat(negativeAmount.value()).isEqualTo(new BigDecimal("-3.40"));
    }

    @Test
    void constructorShouldThrowWhenValueIsNull() {
        assertThatThrownBy(() -> new MonetaryAmount(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(MonetaryAmount.INVALID_ERROR_CODE);
    }

    @Test
    void addAndSubtractShouldReturnExpectedAmounts() {
        // Arrange
        var a = new MonetaryAmount(new BigDecimal("10.50"));
        var b = new MonetaryAmount(new BigDecimal("4.25"));

        // Assert
        assertThat(a.add(b)).isEqualTo(new MonetaryAmount(new BigDecimal("14.75")));
        assertThat(a.subtract(b)).isEqualTo(new MonetaryAmount(new BigDecimal("6.25")));
    }

    @Test
    void compareToShouldOrderNumerically() {
        // Arrange
        var lower = new MonetaryAmount(new BigDecimal("9.99"));
        var same = new MonetaryAmount(new BigDecimal("10.0"));
        var sameTwoDecimals = new MonetaryAmount(new BigDecimal("10.00"));
        var higher = new MonetaryAmount(new BigDecimal("10.01"));

        // Assert
        assertThat(lower).isLessThan(same);
        assertThat(same.compareTo(sameTwoDecimals)).isEqualByComparingTo(0);
        assertThat(higher).isGreaterThan(same);
    }

    @Test
    void toStringShouldReturnScaledDecimalString() {
        var amount = new MonetaryAmount(new BigDecimal("12.5"));
        assertThat(amount.toString()).hasToString("12.50");
    }

    @Test
    void converterShouldConvertBothDirectionsAndHandleNulls() {
        // Arrange
        var converter = new MonetaryAmountConverter();
        var amount = new MonetaryAmount(new BigDecimal("42.50"));

        // Assert
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToDatabaseColumn(amount)).isEqualTo(new BigDecimal("42.50"));
        assertThat(converter.convertToEntityAttribute(null)).isNull();
        assertThat(converter.convertToEntityAttribute(new BigDecimal("42.5"))).isEqualTo(amount);
    }
}
