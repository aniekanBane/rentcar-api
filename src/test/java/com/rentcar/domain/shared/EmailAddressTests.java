package com.rentcar.domain.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for the {@link EmailAddress}. */
class EmailAddressTests {

    @Test
    void constructorShouldTrimAndLowercaseValidEmail() {
        // Arrange & Act
        var email = new EmailAddress("  User.Name+Tag@Example.COM  ");

        // Assert
        assertThat(email.value()).isEqualTo("user.name+tag@example.com");
        assertThat(email.toString()).hasToString("user.name+tag@example.com");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(
            strings = {"   ", "plainaddress", "@example.com", "user@", "user@domain", "user@domain.c", "a b@c.com"})
    void constructorShouldThrowWhenEmailIsInvalid(String invalidEmail) {
        // Act & Assert
        assertThatThrownBy(() -> new EmailAddress(invalidEmail))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(EmailAddress.INVALID_ERROR_CODE);
    }

    @Test
    void constructorShouldThrowWhenEmailExceedsMaxLength() {
        // Arrange
        String local = "a".repeat(64);
        String domain = "b".repeat(EmailAddress.MAX_LENGTH - local.length() - "@.com".length() + 1) + ".com";
        String tooLong = local + "@" + domain;

        // Act & Assert
        assertThat(tooLong).hasSizeGreaterThan(EmailAddress.MAX_LENGTH);
        assertThatThrownBy(() -> new EmailAddress(tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(EmailAddress.INVALID_ERROR_CODE);
    }

    @ParameterizedTest
    @ValueSource(strings = {"john.doe@example.com", "  ALICE@SUB.DOMAIN.FR  "})
    void isValidShouldReturnTrueForValidEmails(String rawEmail) {
        assertThat(EmailAddress.isValid(rawEmail)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "invalid", "user@domain", "user@domain.c"})
    void isValidShouldReturnFalseForInvalidEmails(String rawEmail) {
        assertThat(EmailAddress.isValid(rawEmail)).isFalse();
    }

    @Test
    void converterShouldConvertBothDirectionsAndHandleNulls() {
        // Arrange
        var converter = new EmailAddressConverter();
        var email = new EmailAddress("Test@Example.com");

        // Assert
        assertThat(converter.convertToDatabaseColumn(null)).isNull();
        assertThat(converter.convertToDatabaseColumn(email)).isEqualTo("test@example.com");
        assertThat(converter.convertToEntityAttribute(null)).isNull();
        assertThat(converter.convertToEntityAttribute("Test@Example.com")).isEqualTo(email);
    }
}
