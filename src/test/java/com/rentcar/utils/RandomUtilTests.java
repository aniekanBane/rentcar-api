package com.rentcar.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test suite for the {@link RandomUtil} utility class. */
class RandomUtilTests {

    @Test
    void generateAlphaNumericStringShouldReturnEightAlphanumericCharactersByDefault() {
        // Act
        String result = RandomUtil.StringGen.generateAlphaNumericString();

        // Assert
        assertThat(result).hasSize(8).matches("^[A-Za-z0-9]{8}$");
    }

    @Test
    void generateAlphaNumericStringShouldReturnEmptyStringWhenLengthIsZero() {
        // Act
        String result = RandomUtil.StringGen.generateAlphaNumericString(0);

        // Assert
        assertThat(result).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 16, 64})
    void generateAlphaNumericStringShouldReturnRequestedLengthOfAlphanumericCharacters(int length) {
        // Act
        String result = RandomUtil.StringGen.generateAlphaNumericString(length);

        // Assert
        assertThat(result).hasSize(length).matches("^[A-Za-z0-9]+$");
    }

    @Test
    void generateAlphaStringShouldReturnEightAlphabeticCharactersByDefault() {
        // Act
        String result = RandomUtil.StringGen.generateAlphaString();

        // Assert
        assertThat(result).hasSize(8).matches("^[A-Za-z]{8}$");
    }

    @Test
    void generateAlphaStringShouldReturnEmptyStringWhenLengthIsZero() {
        // Act
        String result = RandomUtil.StringGen.generateAlphaString(0);

        // Assert
        assertThat(result).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 16, 64})
    void generateAlphaStringShouldReturnRequestedLengthOfAlphabeticCharacters(int length) {
        // Act
        String result = RandomUtil.StringGen.generateAlphaString(length);

        // Assert
        assertThat(result).hasSize(length).matches("^[A-Za-z]+$");
    }
}
