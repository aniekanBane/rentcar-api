package com.rentcar.persistence.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentcar.domain.customer.Customer;

/** Defines a contract for performing operations on a {@link Customer} data store. */
public interface CustomerRepository extends JpaRepository<Customer, UUID> {}
