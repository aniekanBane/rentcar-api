package com.rentcar.features.shared.api;

import org.jspecify.annotations.Nullable;

public record AddressDetail(
        String country,
        String city,
        String line,
        @Nullable String stateOrProvince,
        @Nullable String postalCode) {}
