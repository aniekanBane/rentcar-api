package com.rentcar.domain.shared;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Represents a person with basic personal information. */
@MappedSuperclass
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class Person extends AuditableEntity {

    /** Maximum allowed character length for a single name ({@value} characters). */
    public static final int NAME_MAX_LENGTH = 32;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String lastName;

    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String firstName;

    @Column(nullable = false)
    private LocalDate dateOfBirth;

    /**
     * Constructs a {@link Person} instance with the provided personal information.
     *
     * @param lastName the last name of the person
     * @param firstName the first name of the person
     * @param dateOfBirth the date of birth of the person
     * @throws DomainException if any of the provided values are invalid
     */
    protected Person(String lastName, String firstName, LocalDate dateOfBirth) {
        this.lastName = validateLastName(lastName);
        this.firstName = validateFirstName(firstName);
        this.dateOfBirth = validateDateOfBirth(dateOfBirth);
    }

    /**
     * Returns the full name of the person in the format "FirstName LastName".
     *
     * @return the full name of the person
     */
    public String getFullName() {
        return this.firstName + " " + this.lastName;
    }

    /**
     * Sets the name of the person.
     *
     * @param lastName the last name of the person
     * @param firstName the first name of the person
     * @throws DomainException if any of the provided values are invalid
     */
    public void setName(String lastName, String firstName) {
        this.lastName = validateLastName(lastName);
        this.firstName = validateFirstName(firstName);
    }

    /**
     * Sets the date of birth of the person.
     *
     * @param dateOfBirth the date of birth of the person
     * @throws DomainException if the provided value is invalid
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = validateDateOfBirth(dateOfBirth);
    }

    private static LocalDate validateDateOfBirth(LocalDate dateOfBirth) {
        final String paramName = "Person date of birth";

        DomainAssert.notNull(dateOfBirth, PersonErrorCode.INVALID_DATE_OF_BIRTH, paramName, null);
        return dateOfBirth;
    }

    private static String validateLastName(String name) {
        return validateName(name, "Person last name");
    }

    private static String validateFirstName(String name) {
        return validateName(name, "Person first name");
    }

    private static String validateName(String name, String paramName) {
        String normalizedName = name == null ? null : name.trim();
        DomainAssert.notEmpty(normalizedName, PersonErrorCode.INVALID_NAME, paramName, null);
        DomainAssert.hasMaxLength(normalizedName, NAME_MAX_LENGTH, PersonErrorCode.INVALID_NAME, paramName, null);

        return normalizedName;
    }
}
