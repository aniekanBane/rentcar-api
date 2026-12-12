package com.rentcar.domain.customer;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.Address;

/**
 * Represents a customer's address.
 *
 * @implNote {@link Embeddable} inheritance is currently not supported by JPA. We use composition to include an
 *     {@link Address} object (nested Embeddable), allowing for the reuse of the address structure while adding
 *     customer-specific attributes.
 */
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CustomerAddress {

    @Embedded
    private Address address;

    @EqualsAndHashCode.Exclude
    @Column(name = "address_is_temporary", nullable = false)
    private boolean isTemporary;

    public CustomerAddress(
            String country,
            String city,
            String line,
            @Nullable String postalCode,
            @Nullable String stateOrProvince,
            boolean isTemporary) {
        this.address = new Address(country, city, line, postalCode, stateOrProvince);
        this.isTemporary = isTemporary;
    }

    public String getCountry() {
        return this.address.getCountry();
    }

    public String getCity() {
        return this.address.getCity();
    }

    public String getLine() {
        return this.address.getLine();
    }

    public @Nullable String getPostalCode() {
        return this.address.getPostalCode();
    }

    public @Nullable String getStateOrProvince() {
        return this.address.getStateOrProvince();
    }

    public boolean isTemporary() {
        return this.isTemporary;
    }

    @Override
    public String toString() {
        return this.address.toString();
    }
}
