package com.rentcar.domain.rental;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link RentalPackageUtil}. */
class RentalPackageUtilTests {

    private static Stream<Arguments> packageMultipliers() {
        return Stream.of(
                Arguments.of(RentalPackage.DAILY, 1.00),
                Arguments.of(RentalPackage.WEEKLY, 0.88),
                Arguments.of(RentalPackage.WEEKEND, 0.95),
                Arguments.of(RentalPackage.MONTHLY, 0.82));
    }

    @ParameterizedTest
    @MethodSource("packageMultipliers")
    void getMultiplierShouldReturnExpectedMultiplier(RentalPackage rentalPackage, double expectedMultiplier) {
        assertThat(RentalPackageUtil.getMultiplier(rentalPackage)).isEqualTo(expectedMultiplier);
    }

    @Test
    void getMultiplierShouldThrowWhenRentalPackageIsNull() {
        assertThatThrownBy(() -> RentalPackageUtil.getMultiplier(null)).isInstanceOf(NullPointerException.class);
    }
}
