package com.rentcar.utils;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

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
}
