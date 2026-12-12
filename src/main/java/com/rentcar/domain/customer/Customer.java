package com.rentcar.domain.customer;

import java.time.LocalDate;
import java.time.YearMonth;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.DomainAssert;
import com.rentcar.domain.shared.EmailAddress;
import com.rentcar.domain.shared.Person;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;
import com.rentcar.utils.StringUtil;

/** Represents a customer that can rent a vehicle. */
@Entity
@Table(
        name = "customers",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_customers_email_address", columnNames = "email_address"),
            @UniqueConstraint(name = "uk_customers_phone_number", columnNames = "phone_number"),
            @UniqueConstraint(name = "uk_customers_license_number", columnNames = "license_number")
        },
        indexes = {@Index(name = "ix_customers_name", columnList = "last_name, first_name")})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Customer extends Person {

    public static final int AVATAR_LOCATION_MAX_LENGTH = 255;

    @Column(nullable = false, length = EmailAddress.MAX_LENGTH)
    private EmailAddress emailAddress;

    @Column(nullable = false, length = PhoneNumber.MAX_LENGTH)
    private PhoneNumber phoneNumber;

    @Embedded
    private DriverLicense driverLicense;

    @Embedded
    private CustomerAddress address;

    @Embedded
    private @Nullable BankCard bankCard;

    @Column(length = AVATAR_LOCATION_MAX_LENGTH)
    private @Nullable String avatarLocation;

    /**
     * Constructs a new {@code Customer} instance with the specified parameters.
     *
     * @param lastName the last name of the customer
     * @param firstName the first name of the customer
     * @param dateOfBirth the date of birth of the customer
     * @param emailAddress the unique email address of the customer
     * @param phoneNumber the unique phone number of the customer
     * @param driverLicense the driver's license of the customer
     * @param address the address of the customer
     * @throws DomainException if any of the parameters are invalid according to the validation rules defined.
     */
    public Customer(
            String lastName,
            String firstName,
            LocalDate dateOfBirth,
            EmailAddress emailAddress,
            PhoneNumber phoneNumber,
            DriverLicense driverLicense,
            CustomerAddress address) {
        super(lastName, firstName, dateOfBirth);
        this.emailAddress = validateEmailAddress(emailAddress);
        this.phoneNumber = validatePhoneNumber(phoneNumber);
        this.driverLicense = validateDriverLicense(driverLicense);
        this.address = validateAddress(address);
    }

    public void setEmailAddress(EmailAddress emailAddress) {
        this.emailAddress = validateEmailAddress(emailAddress);
    }

    public void setPhoneNumber(PhoneNumber phoneNumber) {
        this.phoneNumber = validatePhoneNumber(phoneNumber);
    }

    public void setDriverLicense(DriverLicense driverLicense) {
        this.driverLicense = validateDriverLicense(driverLicense);
    }

    public void setAddress(CustomerAddress address) {
        this.address = validateAddress(address);
    }

    public void setBankCard(@Nullable BankCard bankCard) {
        this.bankCard = bankCard;
    }

    public void setAvatarLocation(@Nullable String avatarLocation) {
        if (StringUtil.isNullOrBlank(avatarLocation)) {
            this.avatarLocation = null;
            return;
        }

        final String paramName = "Customer avatar location";
        String trimmed = avatarLocation.trim();
        DomainAssert.hasMaxLength(
                trimmed, AVATAR_LOCATION_MAX_LENGTH, CustomerErrorCode.INVALID_AVATAR_LOCATION, paramName, null);

        this.avatarLocation = trimmed;
    }

    /**
     * Checks whether the customer has a bank card that is valid at the given month.
     *
     * @param currentMonth the reference year-month to check against
     * @return {@code true} if a bank card is present and not expired at {@code currentMonth}, {@code false} otherwise
     */
    public boolean hasValidBankCard(YearMonth currentMonth) {
        return this.bankCard != null && this.bankCard.isValidAt(currentMonth);
    }

    /**
     * Checks whether the customer's driver's license is valid at the given month.
     *
     * @param currentMonth the reference year-month to check against
     * @return {@code true} if the driver's license is not expired at {@code currentMonth}, {@code false} otherwise
     */
    public boolean hasValidDriverLicense(YearMonth currentMonth) {
        return this.driverLicense.isValidAt(currentMonth);
    }

    private static EmailAddress validateEmailAddress(EmailAddress emailAddress) {
        final String paramName = "Customer email address";
        DomainAssert.notNull(emailAddress, CustomerErrorCode.INVALID_EMAIL_ADDRESS, paramName, null);

        return emailAddress;
    }

    private static PhoneNumber validatePhoneNumber(PhoneNumber phoneNumber) {
        final String paramName = "Customer phone number";
        DomainAssert.notNull(phoneNumber, CustomerErrorCode.INVALID_PHONE_NUMBER, paramName, null);

        return phoneNumber;
    }

    private static DriverLicense validateDriverLicense(DriverLicense driverLicense) {
        final String paramName = "Customer driver license";
        DomainAssert.notNull(driverLicense, CustomerErrorCode.INVALID_DRIVER_LICENSE, paramName, null);

        return driverLicense;
    }

    private static CustomerAddress validateAddress(CustomerAddress address) {
        final String paramName = "Customer address";
        DomainAssert.notNull(address, CustomerErrorCode.INVALID_ADDRESS, paramName, null);

        return address;
    }
}
