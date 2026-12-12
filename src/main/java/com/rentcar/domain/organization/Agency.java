package com.rentcar.domain.organization;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.AuditableEntity;
import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.PhoneNumber;

/** Represents a car rental agency branch. */
@Entity
@Table(
        name = "agencies",
        uniqueConstraints = {@UniqueConstraint(name = "uk_agencies_name", columnNames = "name")},
        indexes = {@Index(name = "ix_agencies_city", columnList = "address_city")})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Agency extends AuditableEntity {

    public static final int NAME_MAX_LENGTH = 128;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String name;

    @Embedded
    private Address address;

    @Column(nullable = false, length = PhoneNumber.MAX_LENGTH)
    private PhoneNumber contactNumber;

    @OneToMany(mappedBy = "agency", fetch = FetchType.LAZY)
    @OrderBy("role DESC, lastName ASC")
    private List<Employee> employees = new ArrayList<>();

    @OneToMany(mappedBy = "agency", fetch = FetchType.LAZY)
    @OrderBy("make ASC, model ASC, year DESC, category ASC")
    private List<Vehicle> vehicles = new ArrayList<>();

    public Agency(String name, Address address, PhoneNumber contactNumber) {
        this.name = validateName(name);
        this.address = validateAddress(address);
        this.contactNumber = validateContactNumber(contactNumber);
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public String getCity() {
        return this.address.getCity();
    }

    public void setAddress(Address address) {
        this.address = validateAddress(address);
    }

    public void setContactNumber(PhoneNumber contactNumber) {
        this.contactNumber = validateContactNumber(contactNumber);
    }

    public List<Employee> getEmployees() {
        return Collections.unmodifiableList(this.employees);
    }

    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(this.vehicles);
    }

    public void addVehicle(Vehicle vehicle) {
        validateVehicle(vehicle);
        if (!this.vehicles.contains(vehicle)) {
            this.vehicles.add(vehicle);
        }

        if (vehicle.getAgency() != this) { // check updated agency reference to avoid recursion
            vehicle.setAgency(this);
        }
    }

    public void removeVehicle(Vehicle vehicle) {
        validateVehicle(vehicle);
        if (this.vehicles.remove(vehicle) && vehicle.getAgency() == this) {
            vehicle.setAgency(null);
        }
    }

    void addEmployeeInternal(Employee employee) {
        validateEmployee(employee);
        if (!this.employees.contains(employee)) {
            this.employees.add(employee);
        }
    }

    void removeEmployeeInternal(Employee employee) {
        this.employees.remove(employee);
    }

    private static String validateName(String name) {
        final String paramName = "Agency name";
        var trimmed = name == null ? null : name.trim();

        DomainAssert.notEmpty(trimmed, AgencyErrorCode.INVALID_NAME, paramName, null);
        DomainAssert.hasMaxLength(trimmed, NAME_MAX_LENGTH, AgencyErrorCode.INVALID_NAME, paramName, null);

        return trimmed;
    }

    private static Address validateAddress(Address address) {
        final String paramName = "Agency address";
        DomainAssert.notNull(address, AgencyErrorCode.INVALID_ADDRESS, paramName, null);

        return address;
    }

    private static PhoneNumber validateContactNumber(PhoneNumber contactNumber) {
        final String paramName = "Agency contact number";
        DomainAssert.notNull(contactNumber, AgencyErrorCode.INVALID_CONTACT_NUMBER, paramName, null);

        return contactNumber;
    }

    private static void validateVehicle(Vehicle vehicle) {
        final String paramName = "Vehicle reference";
        DomainAssert.notNull(vehicle, AgencyErrorCode.INVALID_VEHICLE_REFERENCE, paramName, null);
    }

    private static void validateEmployee(Employee employee) {
        final String paramName = "Employee reference";
        DomainAssert.notNull(employee, AgencyErrorCode.INVALID_EMPLOYEE_REFERENCE, paramName, null);
    }
}
