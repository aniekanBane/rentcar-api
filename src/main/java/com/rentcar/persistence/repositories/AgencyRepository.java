package com.rentcar.persistence.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentcar.domain.organization.Agency;

/** Defines a contract for performing operations on {@link Agency} data store. */
public interface AgencyRepository extends JpaRepository<Agency, UUID> {}
