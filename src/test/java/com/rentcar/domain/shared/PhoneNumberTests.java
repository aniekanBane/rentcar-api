package com.rentcar.domain.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for the {@link PhoneNumber}. */
class PhoneNumberTests {

    @Test
    void constructorShouldFormatDefaultRegionFrenchNumberToE164() {
        // Arrange & Act
        var phone = new PhoneNumber("  06 12 34 56 78  ");

        // Assert
        assertThat(phone.value()).isEqualTo("+33612345678");
        assertThat(phone.toString()).hasToString("+33612345678");
    }

    @Test
    void ofShouldFormatInternationalNumberToE164() {
        // Arrange & Act
        var phone = PhoneNumber.of(" +1 415 555 2671 ");

        // Assert
        assertThat(phone.value()).isEqualTo("+14155552671");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "123", "not-a-phone", "+33000000000"})
    void constructorShouldThrowWhenPhoneNumberIsInvalid(String invalidPhone) {
        // Act & Assert
        assertThatThrownBy(() -> new PhoneNumber(invalidPhone))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PhoneNumber.INVALID_ERROR_CODE);
    }

    @Test
    void constructorShouldThrowWhenPhoneNumberExceedsMaxLength() {
        // Arrange
        String tooLong = "+33" + "6".repeat(PhoneNumber.MAX_LENGTH);

        // Act & Assert
        assertThatThrownBy(() -> new PhoneNumber(tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PhoneNumber.INVALID_ERROR_CODE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"06 12 34 56 78", "+33612345678", "+1 415 555 2671"})
    void isValidShouldReturnTrueForValidPhoneNumbers(String rawPhone) {
        assertThat(PhoneNumber.isValid(rawPhone)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "123", "not-a-phone"})
    void isValidShouldReturnFalseForInvalidPhoneNumbers(String rawPhone) {
        assertThat(PhoneNumber.isValid(rawPhone)).isFalse();
    }

    @Test
    void converterShouldConvertBothDirectionsAndHandleNulls() {
        // Arrange
        var converter = new PhoneNumberConverter();
        var phone = new PhoneNumber("+33612345678");

        // Assert
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToDatabaseColumn(phone)).isEqualTo("+33612345678");
        assertThat(converter.convertToEntityAttribute(null)).isNull();
        assertThat(converter.convertToEntityAttribute("06 12 34 56 78")).isEqualTo(phone);
    }
}
