package com.rentcar.persistence.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rentcar.domain.organization.Employee;

/** Defines a contract for performing operations on {@link Employee} data store. */
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {}
