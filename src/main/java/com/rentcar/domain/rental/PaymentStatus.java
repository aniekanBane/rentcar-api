package com.rentcar.domain.rental;

/** Represents the status of a {@link RentalPayment payment} made on a {@link RentalContract}. */
public enum PaymentStatus {
    PENDING,
    APPROVED,
    DECLINED,
}
