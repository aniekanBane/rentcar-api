package com.rentcar.persistence.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentcar.domain.inventory.Vehicle;

/** Defines a contract for performing operations on a {@link Vehicle} data store. */
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {}
