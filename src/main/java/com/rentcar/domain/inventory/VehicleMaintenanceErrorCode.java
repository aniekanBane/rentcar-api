package com.rentcar.domain.inventory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class VehicleMaintenanceErrorCode {

    public static final String INVALID_VEHICLE_REFERENCE = "vehicle.maintenance.invalid_vehicle_reference";
    public static final String INVALID_START_DATE = "vehicle.maintenance.invalid_start_date";
    public static final String INVALID_END_DATE = "vehicle.maintenance.invalid_end_date";
    public static final String INVALID_DESCRIPTION = "vehicle.maintenance.invalid_description";
}
