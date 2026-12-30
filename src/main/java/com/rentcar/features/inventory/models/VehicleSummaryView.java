package com.rentcar.features.inventory.models;

import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.shared.MonetaryAmount;

public interface VehicleSummaryView {
    UUID getId();

    String getVin();

    String getRegistrationNumber();

    String getMake();

    String getModel();

    String getColor();

    int getYear();

    VehicleCategory getCategory();

    MonetaryAmount getDailyBaseRate();

    VehicleStatus getStatus();

    @Nullable Double getKilometersDriven();

    @Nullable String getFeaturedImageLocation();

    @Nullable AgencyView getAgency();

    interface AgencyView {
        UUID getId();

        String getName();

        AddressView getAddress();

        interface AddressView {
            String getCountry();

            String getCity();
        }
    }
}
