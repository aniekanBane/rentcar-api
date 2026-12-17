package com.rentcar.utils;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test suite for the {@link CollectionUtil} utility. */
class CollectionUtilTests {

    private static Stream<Arguments> duplicateCases() {
        return Stream.of(
                Arguments.of((Object) null, false),
                Arguments.of(List.of(), false),
                Arguments.of(List.of("first", "second", "third"), false),
                Arguments.of(List.of(new String("same"), new String("same")), true),
                Arguments.of(Arrays.asList(null, null), true));
    }

    private static Stream<Arguments> nullOrEmptyCases() {
        return Stream.of(
                Arguments.of((Object) null, true),
                Arguments.of(List.of(), true),
                Arguments.of(List.of("value"), false));
    }

    @ParameterizedTest
    @MethodSource("duplicateCases")
    void hasDuplicatesShouldMatchWhetherCollectionContainsDuplicates(Collection<?> collection, boolean expected) {
        assertThat(CollectionUtil.hasDuplicates(collection)).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("nullOrEmptyCases")
    void isNullOrEmptyShouldMatchWhetherCollectionIsNullOrEmpty(Collection<?> collection, boolean expected) {
        assertThat(CollectionUtil.isNullOrEmpty(collection)).isEqualTo(expected);
    }
}
