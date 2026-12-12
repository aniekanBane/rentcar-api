package com.rentcar.domain.rental;

import java.util.Objects;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Provides utility methods for {@link RentalPackage}. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class RentalPackageUtil {

    /**
     * Returns the multiplier associated with the given {@link RentalPackage}.
     *
     * @param rentalPackage the rental package.
     * @return the multiplier for the rental package.
     * @throws NullPointerException if {@code rentalPackage} is null.
     */
    public static double getMultiplier(RentalPackage rentalPackage) {
        rentalPackage = Objects.requireNonNull(rentalPackage, "rentalPackage must not be null");

        return switch (rentalPackage) {
            case DAILY -> 1.00;
            case WEEKLY -> 0.88;
            case WEEKEND -> 0.95;
            case MONTHLY -> 0.82;
        };
    }
}
