package com.rentcar.features.inventory.services;

import org.springframework.data.domain.Page;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;
import com.rentcar.features.inventory.models.VehicleDetailDto;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.features.inventory.models.VehicleSummaryView;
import com.rentcar.features.shared.models.PageCriteria;

/** Defines a contract for managing the inventory aggregate. */
public interface InventoryService {

    /**
     * Registers a new {@link Vehicle} in the inventory.
     *
     * @param command the command containing vehicle registration details
     * @return the details of the newly registered vehicle
     */
    VehicleDetailDto registerVehicle(RegisterVehicleCommand command);

    /**
     * Retrive all {@link Vehicle vehicles} in the inventory based on the provided filter.
     *
     * @param filter the filter to apply to the vehicle list
     * @param pageCriteria the criteria for pagination
     * @return a paged collection of vehicles that match the filter, otherwise an empty collection if no matches are
     *     found
     */
    Page<VehicleSummaryView> listVehicles(VehicleListFilter filter, PageCriteria pageCriteria);
}
