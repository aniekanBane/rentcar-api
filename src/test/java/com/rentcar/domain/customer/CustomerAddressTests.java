package com.rentcar.domain.customer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test suite for {@link CustomerAddress}. */
class CustomerAddressTests {

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void constructorShouldSetIsTemporaryAndDelegateAddressGetters(boolean isTemporary) {
        // Arrange & Act
        var address = new CustomerAddress("FR", "Paris", "10 Rue de Rivoli", "75001", "Île-de-France", isTemporary);

        // Assert
        assertThat(address.isTemporary()).isEqualTo(isTemporary);
        assertThat(address.getCountry()).isEqualTo("FR");
        assertThat(address.getCity()).isEqualTo("Paris");
        assertThat(address.getLine()).isEqualTo("10 Rue de Rivoli");
        assertThat(address.getPostalCode()).isEqualTo("75001");
        assertThat(address.getStateOrProvince()).isEqualTo("Île-de-France");
    }

    @Test
    void toStringShouldDelegateToAddress() {
        // Arrange
        var address = new CustomerAddress("FR", "Paris", "10 Rue de Rivoli", "75001", null, true);

        // Act & Assert
        assertThat(address).hasToString("10 Rue de Rivoli, Paris 75001, FR");
    }

    @Test
    void equalsAndHashCodeShouldCompareByAddressAndExcludeIsTemporary() {
        // Arrange
        var permanent = new CustomerAddress("fr", "Paris", "10 Rue de Rivoli", "75001", null, false);
        var temporary = new CustomerAddress("FR", "Paris", "10 Rue de Rivoli", "75001", "  ", true);
        var different = new CustomerAddress("FR", "Lyon", "5 Place Bellecour", "69002", null, false);

        // Assert
        assertThat(permanent).isEqualTo(temporary).hasSameHashCodeAs(temporary).isNotEqualTo(different);
    }
}
