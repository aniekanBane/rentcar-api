package com.rentcar.domain.inventory;

import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Provides utility methods for {@link VehicleStatus}. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VehicleStatusUtil {

    private static final Map<VehicleStatus, EnumSet<VehicleStatus>> statusTransitions = Map.of(
            VehicleStatus.AVAILABLE, EnumSet.of(VehicleStatus.RENTED, VehicleStatus.MAINTENANCE),
            VehicleStatus.RENTED, EnumSet.of(VehicleStatus.AVAILABLE, VehicleStatus.MAINTENANCE),
            VehicleStatus.MAINTENANCE, EnumSet.of(VehicleStatus.AVAILABLE));

    /**
     * Checks if a transition from the current status to the new status is valid.
     *
     * @param currentStatus the current status of the vehicle.
     * @param newStatus the new status to transition to.
     * @return {@code true} if the transition is valid, {@code false} otherwise.
     * @see VehicleStatus
     * @throws NullPointerException if either {@code currentStatus} or {@code newStatus} is null.
     */
    public static boolean canTransition(VehicleStatus currentStatus, VehicleStatus newStatus) {
        currentStatus = Objects.requireNonNull(currentStatus, "currentStatus must not be null.");
        newStatus = Objects.requireNonNull(newStatus, "newStatus must not be null.");

        return statusTransitions
                .getOrDefault(currentStatus, EnumSet.noneOf(VehicleStatus.class))
                .contains(newStatus);
    }
}
