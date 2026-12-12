package com.rentcar.domain.rental;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link ReservationStatusUtil}. */
class ReservationStatusUtilTests {

    private static Stream<Arguments> validTransitions() {
        return Stream.of(
                Arguments.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED),
                Arguments.of(ReservationStatus.PENDING, ReservationStatus.CANCELLED),
                Arguments.of(ReservationStatus.CONFIRMED, ReservationStatus.COMPLETED),
                Arguments.of(ReservationStatus.CONFIRMED, ReservationStatus.CANCELLED));
    }

    private static Stream<Arguments> invalidTransitions() {
        return Stream.of(
                Arguments.of(ReservationStatus.PENDING, ReservationStatus.PENDING),
                Arguments.of(ReservationStatus.PENDING, ReservationStatus.COMPLETED),
                Arguments.of(ReservationStatus.CONFIRMED, ReservationStatus.CONFIRMED),
                Arguments.of(ReservationStatus.CONFIRMED, ReservationStatus.PENDING),
                Arguments.of(ReservationStatus.CANCELLED, ReservationStatus.PENDING),
                Arguments.of(ReservationStatus.CANCELLED, ReservationStatus.CONFIRMED),
                Arguments.of(ReservationStatus.CANCELLED, ReservationStatus.CANCELLED),
                Arguments.of(ReservationStatus.CANCELLED, ReservationStatus.COMPLETED),
                Arguments.of(ReservationStatus.COMPLETED, ReservationStatus.PENDING),
                Arguments.of(ReservationStatus.COMPLETED, ReservationStatus.CONFIRMED),
                Arguments.of(ReservationStatus.COMPLETED, ReservationStatus.CANCELLED),
                Arguments.of(ReservationStatus.COMPLETED, ReservationStatus.COMPLETED));
    }

    @ParameterizedTest
    @MethodSource("validTransitions")
    void canTransitionShouldReturnTrueForValidTransitions(
            ReservationStatus currentStatus, ReservationStatus newStatus) {
        assertThat(ReservationStatusUtil.canTransition(currentStatus, newStatus))
                .isTrue();
    }

    @ParameterizedTest
    @MethodSource("invalidTransitions")
    void canTransitionShouldReturnFalseForInvalidTransitions(
            ReservationStatus currentStatus, ReservationStatus newStatus) {
        assertThat(ReservationStatusUtil.canTransition(currentStatus, newStatus))
                .isFalse();
    }

    @Test
    void canTransitionShouldThrowWhenEitherStatusIsNull() {
        assertThatThrownBy(() -> ReservationStatusUtil.canTransition(null, ReservationStatus.CONFIRMED))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> ReservationStatusUtil.canTransition(ReservationStatus.PENDING, null))
                .isInstanceOf(NullPointerException.class);
    }
}
