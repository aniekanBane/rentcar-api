package com.rentcar.objectfactories;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.Address;
import com.rentcar.domain.shared.PhoneNumber;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class OrganizationTestFactory {

    public static Agency validAgency() {
        return agencyBuilder().build();
    }

    public static AgencyBuilder agencyBuilder() {
        return new AgencyBuilder();
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class AgencyBuilder {

        private String name = "RentCar Agency";
        private Address address = AddressTestFactory.validAddress();
        private PhoneNumber contactNumber = new PhoneNumber("+33142685500");

        public AgencyBuilder useSeed(int seed) {
            seed = Math.abs(seed);

            this.name = "RentCar Agency " + seed;
            this.address = AddressTestFactory.addressBuilder().useSeed(seed).build();
            this.contactNumber = new PhoneNumber("+3314268" + String.format("%04d", seed % 10_000));

            return this;
        }

        public AgencyBuilder name(String name) {
            this.name = name;
            return this;
        }

        public AgencyBuilder address(Address address) {
            this.address = address;
            return this;
        }

        public AgencyBuilder contactNumber(PhoneNumber contactNumber) {
            this.contactNumber = contactNumber;
            return this;
        }

        public Agency build() {
            return new Agency(name, address, contactNumber);
        }
    }
}
