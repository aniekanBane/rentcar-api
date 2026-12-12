package com.rentcar.domain.organization;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link Employee}. */
class EmployeeTests {

    private static final LocalDate VALID_DOB = LocalDate.of(1992, 5, 14);

    private static Employee createValidEmployee() {
        return new Employee("Dupont", "Marie", VALID_DOB, EmployeeRole.AGENT);
    }

    private static Agency createValidAgency(String name) {
        return new Agency(
                name, new Address("FR", "Paris", "10 Rue de Rivoli", "75001", null), PhoneNumber.of("+33142685500"));
    }

    @Test
    void constructorShouldSetFieldsWhenValid() {
        // Arrange & Act
        var employee = new Employee("  Dupont ", " Marie ", VALID_DOB, EmployeeRole.MANAGER);

        // Assert
        assertThat(employee.getLastName()).isEqualTo("Dupont");
        assertThat(employee.getFirstName()).isEqualTo("Marie");
        assertThat(employee.getDateOfBirth()).isEqualTo(VALID_DOB);
        assertThat(employee.getRole()).isEqualTo(EmployeeRole.MANAGER);
        assertThat(employee.getAgency()).isNull();
    }

    @Test
    void constructorShouldThrowWhenRoleIsNull() {
        assertThatThrownBy(() -> new Employee("Dupont", "Marie", VALID_DOB, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(EmployeeErrorCode.INVALID_ROLE);
    }

    @Test
    void setRoleShouldUpdateAndThrowWhenNull() {
        // Arrange
        var employee = createValidEmployee();

        // Act
        employee.setRole(EmployeeRole.MANAGER);

        // Assert
        assertThat(employee.getRole()).isEqualTo(EmployeeRole.MANAGER);

        assertThatThrownBy(() -> employee.setRole(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(EmployeeErrorCode.INVALID_ROLE);
    }

    @Test
    void setAgencyShouldSyncBidirectionalAssociation() {
        // Arrange
        var employee = createValidEmployee();
        var agency1 = createValidAgency("Paris Center");
        var agency2 = createValidAgency("Lyon Part-Dieu");

        // Act: assign to agency1
        employee.setAgency(agency1);
        employee.setAgency(agency1); // idempotent

        // Assert
        assertThat(employee.getAgency()).isSameAs(agency1);
        assertThat(agency1.getEmployees()).containsExactly(employee);

        // Act: reassign to agency2
        employee.setAgency(agency2);

        // Assert
        assertThat(employee.getAgency()).isSameAs(agency2);
        assertThat(agency1.getEmployees()).isEmpty();
        assertThat(agency2.getEmployees()).containsExactly(employee);

        // Act: unassign
        employee.setAgency(null);

        // Assert
        assertThat(employee.getAgency()).isNull();
        assertThat(agency2.getEmployees()).isEmpty();
    }
}
