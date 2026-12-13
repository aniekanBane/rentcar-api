package com.rentcar.application.services.inventory;

/** Defines a contract for managing the inventory aggregate. */
public interface InventoryService {

    /**
     * Registers a new vehicle in the inventory.
     *
     * @param command the command containing vehicle registration details
     * @return the details of the newly registered vehicle
     */
    VehicleDetailDto registerVehicle(RegisterVehicleCommand command);
}
