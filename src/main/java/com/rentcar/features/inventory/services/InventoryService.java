package com.rentcar.features.inventory.services;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;
import com.rentcar.features.inventory.models.VehicleDetailDto;

/** Defines a contract for managing the inventory aggregate. */
public interface InventoryService {

    /**
     * Registers a new {@link Vehicle} in the inventory.
     *
     * @param command the command containing vehicle registration details
     * @return the details of the newly registered vehicle
     */
    VehicleDetailDto registerVehicle(RegisterVehicleCommand command);
}
