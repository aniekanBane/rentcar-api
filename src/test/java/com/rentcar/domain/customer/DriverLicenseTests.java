package com.rentcar.domain.customer;

import java.time.YearMonth;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link DriverLicense}. */
class DriverLicenseTests {

    private static final String VALID_NUMBER = "AB-123-CD";
    private static final YearMonth VALID_EXPIRY = YearMonth.of(2028, 12);

    private static Stream<String> invalidNumbers() {
        return Stream.of(null, "", "   ", "\t\n", "A".repeat(DriverLicense.NUMBER_MAX_LENGTH + 1));
    }

    @Test
    void constructorShouldSetAndTrimFieldsWhenValid() {
        // Arrange & Act
        var license = new DriverLicense("  " + VALID_NUMBER + "  ", VALID_EXPIRY);

        // Assert
        assertThat(license.getNumber()).isEqualTo(VALID_NUMBER);
        assertThat(license.getExpiry()).isEqualTo(VALID_EXPIRY);
    }

    @Test
    void constructorShouldAllowNumberAtMaxLength() {
        // Arrange
        String maxLengthNumber = "A".repeat(DriverLicense.NUMBER_MAX_LENGTH);

        // Act
        var license = new DriverLicense(maxLengthNumber, VALID_EXPIRY);

        // Assert
        assertThat(license.getNumber()).hasSize(DriverLicense.NUMBER_MAX_LENGTH);
    }

    @ParameterizedTest
    @MethodSource("invalidNumbers")
    void constructorShouldThrowWhenNumberIsInvalid(String invalidNumber) {
        // Act & Assert
        assertThatThrownBy(() -> new DriverLicense(invalidNumber, VALID_EXPIRY))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(DriverLicenseErrorCode.INVALID_NUMBER);
    }

    @Test
    void constructorShouldThrowWhenExpiryIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> new DriverLicense(VALID_NUMBER, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(DriverLicenseErrorCode.INVALID_EXPIRY);
    }

    @ParameterizedTest
    @CsvSource({"2028-11, true", "2028-12, true", "2029-01, false"})
    void isValidAtShouldCheckExpirationMonth(YearMonth referenceMonth, boolean expected) {
        // Arrange
        var license = new DriverLicense(VALID_NUMBER, VALID_EXPIRY);

        // Act & Assert
        assertThat(license.isValidAt(referenceMonth)).isEqualTo(expected);
    }

    @Test
    void isValidAtShouldThrowWhenReferenceMonthIsNull() {
        // Arrange
        var license = new DriverLicense(VALID_NUMBER, VALID_EXPIRY);

        // Act & Assert
        assertThatThrownBy(() -> license.isValidAt(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(DriverLicenseErrorCode.INVALID_EXPIRY);
    }

    @Test
    void toStringShouldFormatNumberAndExpiry() {
        // Arrange
        var license = new DriverLicense(VALID_NUMBER, VALID_EXPIRY);

        // Act & Assert
        assertThat(license).hasToString("AB-123-CD (exp 2028-12)");
    }

    @Test
    void equalsShouldCompareByValue() {
        // Arrange
        var first = new DriverLicense(" " + VALID_NUMBER + " ", VALID_EXPIRY);
        var second = new DriverLicense(VALID_NUMBER, VALID_EXPIRY);

        // Assert
        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }
}
