package com.rentcar.persistence.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentcar.domain.rental.RentalReservation;

/** Defines a contract for performing operations on a {@link RentalReservation} data store. */
public interface RentalReservationRepository extends JpaRepository<RentalReservation, UUID> {}
