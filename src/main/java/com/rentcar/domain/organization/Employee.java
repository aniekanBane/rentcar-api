package com.rentcar.domain.organization;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.Person;

/** Represents an employee. */
@Entity
@Table(
        name = "employees",
        indexes = {@Index(name = "ix_employees_name", columnList = "last_name, first_name")})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee extends Person {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EmployeeRole role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agency_id")
    private @Nullable Agency agency;

    public Employee(String lastName, String firstName, LocalDate dateOfBirth, EmployeeRole role) {
        super(lastName, firstName, dateOfBirth);
        this.role = validateRole(role);
    }

    public void setRole(EmployeeRole role) {
        this.role = validateRole(role);
    }

    public void setAgency(@Nullable Agency agency) {
        if (this.agency == agency) {
            return;
        }

        if (this.agency != null) {
            this.agency.removeEmployeeInternal(this);
        }

        this.agency = agency;
        if (agency != null) {
            agency.addEmployeeInternal(this);
        }
    }

    private static EmployeeRole validateRole(EmployeeRole role) {
        final String paramName = "Employee role";
        DomainAssert.notNull(role, EmployeeErrorCode.INVALID_ROLE, paramName, null);

        return role;
    }
}
