package com.rentcar.domain.rental;

import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Provides utility methods for {@link ReservationStatus}. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReservationStatusUtil {

    private static final Map<ReservationStatus, EnumSet<ReservationStatus>> statusTransitions = Map.of(
            ReservationStatus.PENDING, EnumSet.of(ReservationStatus.CONFIRMED, ReservationStatus.CANCELLED),
            ReservationStatus.CONFIRMED, EnumSet.of(ReservationStatus.COMPLETED, ReservationStatus.CANCELLED),
            ReservationStatus.CANCELLED, EnumSet.noneOf(ReservationStatus.class),
            ReservationStatus.COMPLETED, EnumSet.noneOf(ReservationStatus.class));

    /**
     * Checks if a transition from the current status to the new status is valid.
     *
     * @param currentStatus the current status of the reservation.
     * @param newStatus the new status to transition to.
     * @return {@code true} if the transition is valid, {@code false} otherwise.
     * @see ReservationStatus
     * @throws NullPointerException if either {@code currentStatus} or {@code newStatus} is null.
     */
    public static boolean canTransition(ReservationStatus currentStatus, ReservationStatus newStatus) {
        currentStatus = Objects.requireNonNull(currentStatus, "currentStatus must not be null.");
        newStatus = Objects.requireNonNull(newStatus, "newStatus must not be null.");

        return statusTransitions
                .getOrDefault(currentStatus, EnumSet.noneOf(ReservationStatus.class))
                .contains(newStatus);
    }
}
