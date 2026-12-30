package com.rentcar.objectfactories;

import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.shared.Address;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AddressTestFactory {

    public static Address validAddress() {
        return addressBuilder().build();
    }

    public static AddressBuilder addressBuilder() {
        return new AddressBuilder();
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class AddressBuilder {

        private String country = "FR";
        private String city = "Paris";
        private String line = "10 Rue de Rivoli";
        private @Nullable String postalCode = "75001";
        private @Nullable String stateOrProvince = null;

        public AddressBuilder useSeed(int seed) {
            seed = Math.abs(seed);

            this.city = "City " + seed;
            this.line = "Line " + seed;
            this.postalCode = String.format("%05d", seed);
            this.stateOrProvince = (seed % 3 == 0 || seed % 5 == 0) ? "State " + seed : null;

            return this;
        }

        public AddressBuilder country(String country) {
            this.country = country;
            return this;
        }

        public AddressBuilder city(String city) {
            this.city = city;
            return this;
        }

        public AddressBuilder line(String line) {
            this.line = line;
            return this;
        }

        public AddressBuilder postalCode(String postalCode) {
            this.postalCode = postalCode;
            return this;
        }

        public AddressBuilder stateOrProvince(String stateOrProvince) {
            this.stateOrProvince = stateOrProvince;
            return this;
        }

        public Address build() {
            return new Address(country, city, line, postalCode, stateOrProvince);
        }
    }
}
