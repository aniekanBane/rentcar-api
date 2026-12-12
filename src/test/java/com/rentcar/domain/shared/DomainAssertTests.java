package com.rentcar.domain.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for the {@link DomainAssert} utility. */
class DomainAssertTests {

    private static final String ERROR_CODE = "test.error_code";
    private static final String PARAM_NAME = "Test field";

    @Test
    void conditionShouldNotThrowWhenTrue() {
        assertThatCode(() -> DomainAssert.condition(true, ERROR_CODE, "Should not fail"))
                .doesNotThrowAnyException();
    }

    @Test
    void conditionShouldThrowWhenFalse() {
        assertThatThrownBy(() -> DomainAssert.condition(false, ERROR_CODE, "Condition failed"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Condition failed")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void notNullShouldNotThrowWhenObjectIsPresent() {
        assertThatCode(() -> DomainAssert.notNull("value", ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
    }

    @Test
    void notNullShouldThrowWithDefaultMessageWhenNullAndMessageIsNull() {
        assertThatThrownBy(() -> DomainAssert.notNull(null, ERROR_CODE, PARAM_NAME, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("Test field must not be null.")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void notNullShouldThrowWithCustomMessageWhenProvided() {
        assertThatThrownBy(() -> DomainAssert.notNull(null, ERROR_CODE, PARAM_NAME, "Custom null error"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Custom null error")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void notEmptyShouldNotThrowWhenStringIsNonBlank() {
        assertThatCode(() -> DomainAssert.notEmpty("abc", ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void notEmptyShouldThrowWithDefaultMessageWhenNullOrBlank(String invalidValue) {
        assertThatThrownBy(() -> DomainAssert.notEmpty(invalidValue, ERROR_CODE, PARAM_NAME, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("Test field must not be empty.")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void notEmptyShouldThrowWithCustomMessageWhenProvided() {
        assertThatThrownBy(() -> DomainAssert.notEmpty(" ", ERROR_CODE, PARAM_NAME, "Custom empty error"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Custom empty error")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void hasExactLengthShouldNotThrowWhenNullOrExactLength() {
        assertThatCode(() -> DomainAssert.hasExactLength(null, 3, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> DomainAssert.hasExactLength("abc", 3, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "abcd"})
    void hasExactLengthShouldThrowWithDefaultMessageWhenLengthDiffers(String value) {
        String expectedMessage = "Test field must be exactly 3 characters; was: " + value.length() + ".";

        assertThatThrownBy(() -> DomainAssert.hasExactLength(value, 3, ERROR_CODE, PARAM_NAME, null))
                .isInstanceOf(DomainException.class)
                .hasMessage(expectedMessage)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void hasExactLengthShouldThrowWithCustomMessageWhenProvided() {
        assertThatThrownBy(() -> DomainAssert.hasExactLength("ab", 3, ERROR_CODE, PARAM_NAME, "Custom exact error"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Custom exact error")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void hasMaxLengthShouldNotThrowWhenNullOrWithinLimit() {
        assertThatCode(() -> DomainAssert.hasMaxLength(null, 3, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> DomainAssert.hasMaxLength("abc", 3, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
    }

    @Test
    void hasMaxLengthShouldThrowWithDefaultMessageWhenExceeded() {
        assertThatThrownBy(() -> DomainAssert.hasMaxLength("abcd", 3, ERROR_CODE, PARAM_NAME, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("Test field must not exceed 3 characters; was: 4.")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void hasMaxLengthShouldThrowWithCustomMessageWhenProvided() {
        assertThatThrownBy(() -> DomainAssert.hasMaxLength("abcd", 3, ERROR_CODE, PARAM_NAME, "Custom max error"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Custom max error")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void hasMinLengthShouldNotThrowWhenNullOrAtLeastMinLength() {
        assertThatCode(() -> DomainAssert.hasMinLength(null, 3, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> DomainAssert.hasMinLength("abc", 3, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
    }

    @Test
    void hasMinLengthShouldThrowWithDefaultMessageWhenTooShort() {
        assertThatThrownBy(() -> DomainAssert.hasMinLength("ab", 3, ERROR_CODE, PARAM_NAME, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("Test field must be at least 3 characters; was: 2.")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void hasMinLengthShouldThrowWithCustomMessageWhenProvided() {
        assertThatThrownBy(() -> DomainAssert.hasMinLength("ab", 3, ERROR_CODE, PARAM_NAME, "Custom min error"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Custom min error")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void nonNegativeShouldNotThrowWhenNullZeroOrPositive() {
        assertThatCode(() -> DomainAssert.nonNegative(null, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> DomainAssert.nonNegative(0, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> DomainAssert.nonNegative(0.01, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
    }

    @Test
    void nonNegativeShouldThrowWithDefaultMessageWhenNegative() {
        assertThatThrownBy(() -> DomainAssert.nonNegative(-1, ERROR_CODE, PARAM_NAME, null))
                .isInstanceOf(DomainException.class)
                .hasMessage("Test field must be a non-negative number; was: -1.")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void nonNegativeShouldThrowWithCustomMessageWhenProvided() {
        assertThatThrownBy(() -> DomainAssert.nonNegative(-0.5, ERROR_CODE, PARAM_NAME, "Custom non-negative error"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Custom non-negative error")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void positiveShouldNotThrowWhenNullOrPositive() {
        assertThatCode(() -> DomainAssert.positive(null, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
        assertThatCode(() -> DomainAssert.positive(0.01, ERROR_CODE, PARAM_NAME, null))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void positiveShouldThrowWithDefaultMessageWhenZeroOrNegative(int value) {
        String expectedMessage = "Test field must be a positive number; was: " + value + ".";

        assertThatThrownBy(() -> DomainAssert.positive(value, ERROR_CODE, PARAM_NAME, null))
                .isInstanceOf(DomainException.class)
                .hasMessage(expectedMessage)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }

    @Test
    void positiveShouldThrowWithCustomMessageWhenProvided() {
        assertThatThrownBy(() -> DomainAssert.positive(0, ERROR_CODE, PARAM_NAME, "Custom positive error"))
                .isInstanceOf(DomainException.class)
                .hasMessage("Custom positive error")
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(ERROR_CODE);
    }
}
