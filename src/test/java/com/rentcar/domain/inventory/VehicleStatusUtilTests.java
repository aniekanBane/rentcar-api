package com.rentcar.domain.inventory;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link VehicleStatusUtil}. */
class VehicleStatusUtilTests {

    private static Stream<Arguments> validTransitions() {
        return Stream.of(
                Arguments.of(VehicleStatus.AVAILABLE, VehicleStatus.RENTED),
                Arguments.of(VehicleStatus.AVAILABLE, VehicleStatus.MAINTENANCE),
                Arguments.of(VehicleStatus.RENTED, VehicleStatus.AVAILABLE),
                Arguments.of(VehicleStatus.RENTED, VehicleStatus.MAINTENANCE),
                Arguments.of(VehicleStatus.MAINTENANCE, VehicleStatus.AVAILABLE));
    }

    private static Stream<Arguments> invalidTransitions() {
        return Stream.of(
                Arguments.of(VehicleStatus.AVAILABLE, VehicleStatus.AVAILABLE),
                Arguments.of(VehicleStatus.RENTED, VehicleStatus.RENTED),
                Arguments.of(VehicleStatus.MAINTENANCE, VehicleStatus.MAINTENANCE),
                Arguments.of(VehicleStatus.MAINTENANCE, VehicleStatus.RENTED));
    }

    @ParameterizedTest
    @MethodSource("validTransitions")
    void canTransitionShouldReturnTrueForValidTransitions(VehicleStatus currentStatus, VehicleStatus newStatus) {
        assertThat(VehicleStatusUtil.canTransition(currentStatus, newStatus)).isTrue();
    }

    @ParameterizedTest
    @MethodSource("invalidTransitions")
    void canTransitionShouldReturnFalseForInvalidTransitions(VehicleStatus currentStatus, VehicleStatus newStatus) {
        assertThat(VehicleStatusUtil.canTransition(currentStatus, newStatus)).isFalse();
    }

    @Test
    void canTransitionShouldThrowWhenEitherStatusIsNull() {
        assertThatThrownBy(() -> VehicleStatusUtil.canTransition(null, VehicleStatus.AVAILABLE))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> VehicleStatusUtil.canTransition(VehicleStatus.AVAILABLE, null))
                .isInstanceOf(NullPointerException.class);
    }
}
