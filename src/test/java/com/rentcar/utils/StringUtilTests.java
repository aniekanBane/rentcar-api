package com.rentcar.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for the {@link StringUtil} utility. */
class StringUtilTests {

    @ParameterizedTest
    @NullAndEmptySource
    void isNullOrEmptyShouldReturnTrueForNullOrEmpty(String input) {
        assertThat(StringUtil.isNullOrEmpty(input)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {" ", "\t", "a", " abc "})
    void isNullOrEmptyShouldReturnFalseForWhitespaceOrText(String input) {
        assertThat(StringUtil.isNullOrEmpty(input)).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n"})
    void isNullOrBlankShouldReturnTrueForNullEmptyOrWhitespace(String input) {
        assertThat(StringUtil.isNullOrBlank(input)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"a", " a ", "abc"})
    void isNullOrBlankShouldReturnFalseForNonBlankText(String input) {
        assertThat(StringUtil.isNullOrBlank(input)).isFalse();
    }

    @ParameterizedTest
    @CsvSource({"toyota, toyota", "100%, 100\\%", "car_type, car\\_type", "a\\b, a\\\\b", "\\%_, \\\\\\%\\_"})
    void escapeLikePatternShouldEscapeWildcardsAndBackslash(String input, String expected) {
        assertThat(StringUtil.escapeLikePattern(input)).isEqualTo(expected);
    }

    @Test
    void escapeLikePatternShouldReturnEmptyStringWhenEmpty() {
        assertThat(StringUtil.escapeLikePattern("")).isEmpty();
    }

    @Test
    void escapeLikePatternShouldThrowWhenNull() {
        assertThatThrownBy(() -> StringUtil.escapeLikePattern(null)).isInstanceOf(NullPointerException.class);
    }
}
