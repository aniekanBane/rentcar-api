package com.rentcar.domain.customer;

import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.shared.EmailAddress;
import com.rentcar.domain.shared.PhoneNumber;
import com.rentcar.domain.shared.exceptions.DomainException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Unit test suite for {@link Customer}. */
class CustomerTests {

    private static final LocalDate VALID_DOB = LocalDate.of(1995, 6, 15);
    private static final EmailAddress VALID_EMAIL = new EmailAddress("john.doe@example.com");
    private static final PhoneNumber VALID_PHONE = new PhoneNumber("+33612345678");
    private static final DriverLicense VALID_LICENSE = new DriverLicense("AB-123-CD", YearMonth.of(2028, 12));
    private static final CustomerAddress VALID_ADDRESS =
            new CustomerAddress("FR", "Paris", "10 Rue de Rivoli", "75001", null, false);
    private static final BankCard VALID_CARD =
            new BankCard("tok_visa_123", "4242", BankCardType.VISA, YearMonth.of(2028, 12));

    private static Customer createValidCustomer() {
        return new Customer("Doe", "John", VALID_DOB, VALID_EMAIL, VALID_PHONE, VALID_LICENSE, VALID_ADDRESS);
    }

    @Test
    void constructorShouldSetFieldsWhenValid() {
        // Arrange & Act
        var customer = createValidCustomer();

        // Assert
        assertThat(customer.getLastName()).isEqualTo("Doe");
        assertThat(customer.getFirstName()).isEqualTo("John");
        assertThat(customer.getDateOfBirth()).isEqualTo(VALID_DOB);
        assertThat(customer.getEmailAddress()).isEqualTo(VALID_EMAIL);
        assertThat(customer.getPhoneNumber()).isEqualTo(VALID_PHONE);
        assertThat(customer.getDriverLicense()).isEqualTo(VALID_LICENSE);
        assertThat(customer.getAddress()).isEqualTo(VALID_ADDRESS);
        assertThat(customer.getBankCard()).isNull();
        assertThat(customer.getAvatarLocation()).isNull();
    }

    @Test
    void constructorShouldThrowWhenEmailAddressIsNull() {
        // Act & Assert
        assertThatThrownBy(
                        () -> new Customer("Doe", "John", VALID_DOB, null, VALID_PHONE, VALID_LICENSE, VALID_ADDRESS))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_EMAIL_ADDRESS);
    }

    @Test
    void constructorShouldThrowWhenPhoneNumberIsNull() {
        // Act & Assert
        assertThatThrownBy(
                        () -> new Customer("Doe", "John", VALID_DOB, VALID_EMAIL, null, VALID_LICENSE, VALID_ADDRESS))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_PHONE_NUMBER);
    }

    @Test
    void constructorShouldThrowWhenDriverLicenseIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> new Customer("Doe", "John", VALID_DOB, VALID_EMAIL, VALID_PHONE, null, VALID_ADDRESS))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_DRIVER_LICENSE);
    }

    @Test
    void constructorShouldThrowWhenAddressIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> new Customer("Doe", "John", VALID_DOB, VALID_EMAIL, VALID_PHONE, VALID_LICENSE, null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_ADDRESS);
    }

    @Test
    void setEmailAddressShouldUpdateWhenValid() {
        // Arrange
        var customer = createValidCustomer();
        var newEmail = new EmailAddress("jane.doe@example.com");

        // Act
        customer.setEmailAddress(newEmail);

        // Assert
        assertThat(customer.getEmailAddress()).isEqualTo(newEmail);
    }

    @Test
    void setEmailAddressShouldThrowWhenNull() {
        // Arrange
        var customer = createValidCustomer();

        // Act & Assert
        assertThatThrownBy(() -> customer.setEmailAddress(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_EMAIL_ADDRESS);
    }

    @Test
    void setPhoneNumberShouldUpdateWhenValid() {
        // Arrange
        var customer = createValidCustomer();
        var newPhone = new PhoneNumber("+33698765432");

        // Act
        customer.setPhoneNumber(newPhone);

        // Assert
        assertThat(customer.getPhoneNumber()).isEqualTo(newPhone);
    }

    @Test
    void setPhoneNumberShouldThrowWhenNull() {
        // Arrange
        var customer = createValidCustomer();

        // Act & Assert
        assertThatThrownBy(() -> customer.setPhoneNumber(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_PHONE_NUMBER);
    }

    @Test
    void setDriverLicenseShouldUpdateWhenValid() {
        // Arrange
        var customer = createValidCustomer();
        var newLicense = new DriverLicense("XY-987-ZW", YearMonth.of(2030, 5));

        // Act
        customer.setDriverLicense(newLicense);

        // Assert
        assertThat(customer.getDriverLicense()).isEqualTo(newLicense);
    }

    @Test
    void setDriverLicenseShouldThrowWhenNull() {
        // Arrange
        var customer = createValidCustomer();

        // Act & Assert
        assertThatThrownBy(() -> customer.setDriverLicense(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_DRIVER_LICENSE);
    }

    @Test
    void setAddressShouldUpdateWhenValid() {
        // Arrange
        var customer = createValidCustomer();
        var newAddress = new CustomerAddress("FR", "Lyon", "5 Place Bellecour", "69002", null, true);

        // Act
        customer.setAddress(newAddress);

        // Assert
        assertThat(customer.getAddress()).isEqualTo(newAddress);
    }

    @Test
    void setAddressShouldThrowWhenNull() {
        // Arrange
        var customer = createValidCustomer();

        // Act & Assert
        assertThatThrownBy(() -> customer.setAddress(null))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_ADDRESS);
    }

    @Test
    void setBankCardShouldUpdateAndAllowNull() {
        // Arrange
        var customer = createValidCustomer();

        // Act & Assert
        customer.setBankCard(VALID_CARD);
        assertThat(customer.getBankCard()).isEqualTo(VALID_CARD);

        customer.setBankCard(null);
        assertThat(customer.getBankCard()).isNull();
    }

    @Test
    void hasValidBankCardShouldReturnFalseWhenAbsentOrExpiredAndTrueWhenValid() {
        // Arrange
        var customer = createValidCustomer();
        var checkMonth = YearMonth.of(2028, 12);

        // Assert absent
        assertThat(customer.hasValidBankCard(checkMonth)).isFalse();

        // Assert valid
        customer.setBankCard(VALID_CARD);
        assertThat(customer.hasValidBankCard(checkMonth)).isTrue();

        // Assert expired
        assertThat(customer.hasValidBankCard(YearMonth.of(2029, 1))).isFalse();
    }

    @Test
    void hasValidDriverLicenseShouldDelegateToDriverLicense() {
        // Arrange
        var customer = createValidCustomer();

        // Assert
        assertThat(customer.hasValidDriverLicense(YearMonth.of(2028, 12))).isTrue();
        assertThat(customer.hasValidDriverLicense(YearMonth.of(2029, 1))).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"avatars/john.png", "  avatars/john.png  "})
    void setAvatarLocationShouldTrimAndUpdateWhenValid(String validLocation) {
        // Arrange
        var customer = createValidCustomer();

        // Act
        customer.setAvatarLocation(validLocation);

        // Assert
        assertThat(customer.getAvatarLocation()).isEqualTo("avatars/john.png");
    }

    @Test
    void setAvatarLocationShouldAllowMaxLength() {
        // Arrange
        var customer = createValidCustomer();
        String maxLengthLocation = "a".repeat(Customer.AVATAR_LOCATION_MAX_LENGTH);

        // Act
        customer.setAvatarLocation(maxLengthLocation);

        // Assert
        assertThat(customer.getAvatarLocation()).hasSize(Customer.AVATAR_LOCATION_MAX_LENGTH);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t\n"})
    void setAvatarLocationShouldNormalizeNullOrBlankToNull(String blankLocation) {
        // Arrange
        var customer = createValidCustomer();
        customer.setAvatarLocation("avatars/john.png");

        // Act
        customer.setAvatarLocation(blankLocation);

        // Assert
        assertThat(customer.getAvatarLocation()).isNull();
    }

    @Test
    void setAvatarLocationShouldThrowWhenExceedingMaxLength() {
        // Arrange
        var customer = createValidCustomer();
        String tooLong = "a".repeat(Customer.AVATAR_LOCATION_MAX_LENGTH + 1);

        // Act & Assert
        assertThatThrownBy(() -> customer.setAvatarLocation(tooLong))
                .isInstanceOf(DomainException.class)
                .extracting(ex -> ((DomainException) ex).getErrorCode())
                .isEqualTo(CustomerErrorCode.INVALID_AVATAR_LOCATION);
    }
}
