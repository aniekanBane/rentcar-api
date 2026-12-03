package com.rentcar.domain.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for the {@link Address}. */
class AddressTests {

    @Test
    void constructorShouldNormalizeAndSetFieldsWhenValid() {
        // Arrange & Act
        var address = new Address(" fr ", "  Paris  ", "  10 Rue de Rivoli  ", " 75001 ", " Île-de-France ");

        // Assert
        assertThat(address.getCountry()).isEqualTo("FR");
        assertThat(address.getCity()).isEqualTo("Paris");
        assertThat(address.getLine()).isEqualTo("10 Rue de Rivoli");
        assertThat(address.getPostalCode()).isEqualTo("75001");
        assertThat(address.getStateOrProvince()).isEqualTo("Île-de-France");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void constructorShouldNormalizeBlankOptionalFieldsToNull(String blankValue) {
        // Arrange & Act
        var address = new Address("FR", "Paris", "10 Rue de Rivoli", blankValue, blankValue);

        // Assert
        assertThat(address.getPostalCode()).isNull();
        assertThat(address.getStateOrProvince()).isNull();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "F", "FRA", "XX", "12"})
    void constructorShouldThrowWhenCountryIsInvalid(String invalidCountry) {
        // Act & Assert
        assertThatThrownBy(() -> new Address(invalidCountry, "Paris", "10 Rue de Rivoli", null, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AddressErrorCode.INVALID_COUNTRY);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenCityIsNullOrBlank(String invalidCity) {
        // Act & Assert
        assertThatThrownBy(() -> new Address("FR", invalidCity, "10 Rue de Rivoli", null, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AddressErrorCode.INVALID_CITY);
    }

    @Test
    void constructorShouldThrowWhenCityExceedsMaxLength() {
        // Arrange
        String tooLong = "a".repeat(Address.CITY_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> new Address("FR", tooLong, "10 Rue de Rivoli", null, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AddressErrorCode.INVALID_CITY);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void constructorShouldThrowWhenLineIsNullOrBlank(String invalidLine) {
        // Act & Assert
        assertThatThrownBy(() -> new Address("FR", "Paris", invalidLine, null, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AddressErrorCode.INVALID_LINE);
    }

    @Test
    void constructorShouldThrowWhenLineExceedsMaxLength() {
        // Arrange
        String tooLong = "a".repeat(Address.LINE_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> new Address("FR", "Paris", tooLong, null, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AddressErrorCode.INVALID_LINE);
    }

    @Test
    void constructorShouldThrowWhenPostalCodeExceedsMaxLength() {
        // Arrange
        String tooLong = "1".repeat(Address.POSTAL_CODE_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> new Address("FR", "Paris", "10 Rue de Rivoli", tooLong, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AddressErrorCode.INVALID_POSTAL_CODE);
    }

    @Test
    void constructorShouldThrowWhenStateOrProvinceExceedsMaxLength() {
        // Arrange
        String tooLong = "a".repeat(Address.STATE_OR_PROVINCE_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> new Address("FR", "Paris", "10 Rue de Rivoli", null, tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(AddressErrorCode.INVALID_STATE_OR_PROVINCE);
    }

    @Test
    void toStringShouldIncludeAllProvidedFields() {
        // Arrange
        var address = new Address("FR", "Paris", "10 Rue de Rivoli", "75001", "Île-de-France");

        // Act & Assert
        assertThat(address.toString()).hasToString("10 Rue de Rivoli, Paris 75001, Île-de-France, FR");
    }

    @Test
    void toStringShouldOmitOptionalFieldsWhenNull() {
        // Arrange
        var address = new Address("FR", "Paris", "10 Rue de Rivoli", null, null);

        // Act & Assert
        assertThat(address.toString()).hasToString("10 Rue de Rivoli, Paris, FR");
    }

    @Test
    void equalsShouldCompareByValue() {
        // Arrange
        var first = new Address("fr", "Paris", "10 Rue de Rivoli", "75001", null);
        var second = new Address("FR", "Paris", "10 Rue de Rivoli", "75001", "  ");

        // Assert
        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }
}
