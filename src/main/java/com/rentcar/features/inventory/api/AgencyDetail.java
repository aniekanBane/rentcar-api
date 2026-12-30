package com.rentcar.features.inventory.api;

import java.util.UUID;

import com.rentcar.features.shared.api.AddressDetail;

public record AgencyDetail(UUID id, String name, AddressDetail address, String contactNumber) {}
