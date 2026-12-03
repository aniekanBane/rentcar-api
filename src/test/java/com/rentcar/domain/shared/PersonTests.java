package com.rentcar.domain.shared;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for the {@link Person}. */
class PersonTests {

    private static final LocalDate VALID_DOB = LocalDate.of(1995, 6, 15);

    @Test
    void constructorShouldSetAndTrimFieldsWhenValid() {
        // Arrange & Act
        var person = new TestPerson("  Doe  ", "  John  ", VALID_DOB);

        // Assert
        assertThat(person.getLastName()).isEqualTo("Doe");
        assertThat(person.getFirstName()).isEqualTo("John");
        assertThat(person.getDateOfBirth()).isEqualTo(VALID_DOB);
    }

    @Test
    void constructorShouldAllowNamesAtMaxLength() {
        // Arrange
        String maxLengthName = "a".repeat(Person.NAME_MAX_LENGTH);

        // Act
        var person = new TestPerson(maxLengthName, maxLengthName, VALID_DOB);

        // Assert
        assertThat(person.getLastName()).hasSize(Person.NAME_MAX_LENGTH);
        assertThat(person.getFirstName()).hasSize(Person.NAME_MAX_LENGTH);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void constructorShouldThrowWhenLastNameIsNullOrBlank(String invalidLastName) {
        // Act & Assert
        assertThatThrownBy(() -> new TestPerson(invalidLastName, "John", VALID_DOB))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_NAME);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void constructorShouldThrowWhenFirstNameIsNullOrBlank(String invalidFirstName) {
        // Act & Assert
        assertThatThrownBy(() -> new TestPerson("Doe", invalidFirstName, VALID_DOB))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_NAME);
    }

    @Test
    void constructorShouldThrowWhenLastNameExceedsMaxLength() {
        // Arrange
        String tooLong = "a".repeat(Person.NAME_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> new TestPerson(tooLong, "John", VALID_DOB))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_NAME);
    }

    @Test
    void constructorShouldThrowWhenFirstNameExceedsMaxLength() {
        // Arrange
        String tooLong = "a".repeat(Person.NAME_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> new TestPerson("Doe", tooLong, VALID_DOB))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_NAME);
    }

    @Test
    void constructorShouldThrowWhenDateOfBirthIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> new TestPerson("Doe", "John", null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_DATE_OF_BIRTH);
    }

    @Test
    void getFullNameShouldReturnFirstNameFollowedByLastName() {
        // Arrange
        var person = new TestPerson("Doe", "John", VALID_DOB);

        // Act
        String fullName = person.getFullName();

        // Assert
        assertThat(fullName).isEqualTo("John Doe");
    }

    @Test
    void setNameShouldUpdateAndTrimNamesWhenValid() {
        // Arrange
        var person = new TestPerson("Doe", "John", VALID_DOB);

        // Act
        person.setName("  Smith  ", "  Jane  ");

        // Assert
        assertThat(person.getLastName()).isEqualTo("Smith");
        assertThat(person.getFirstName()).isEqualTo("Jane");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void setNameShouldThrowWhenLastNameIsInvalid(String invalidLastName) {
        // Arrange
        var person = new TestPerson("Doe", "John", VALID_DOB);

        // Act & Assert
        assertThatThrownBy(() -> person.setName(invalidLastName, "Jane"))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_NAME);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void setNameShouldThrowWhenFirstNameIsInvalid(String invalidFirstName) {
        // Arrange
        var person = new TestPerson("Doe", "John", VALID_DOB);

        // Act & Assert
        assertThatThrownBy(() -> person.setName("Smith", invalidFirstName))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_NAME);
    }

    @Test
    void setDateOfBirthShouldUpdateDateOfBirthWhenValid() {
        // Arrange
        var person = new TestPerson("Doe", "John", VALID_DOB);
        LocalDate newDob = LocalDate.of(2000, 1, 1);

        // Act
        person.setDateOfBirth(newDob);

        // Assert
        assertThat(person.getDateOfBirth()).isEqualTo(newDob);
    }

    @Test
    void setDateOfBirthShouldThrowWhenNull() {
        // Arrange
        var person = new TestPerson("Doe", "John", VALID_DOB);

        // Act & Assert
        assertThatThrownBy(() -> person.setDateOfBirth(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(PersonErrorCode.INVALID_DATE_OF_BIRTH);
    }

    private static class TestPerson extends Person {
        TestPerson(String lastName, String firstName, LocalDate dateOfBirth) {
            super(lastName, firstName, dateOfBirth);
        }
    }
}
