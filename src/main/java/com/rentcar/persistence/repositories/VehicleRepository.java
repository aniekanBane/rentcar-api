package com.rentcar.persistence.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.rentcar.domain.inventory.Vehicle;

/** Defines a contract for performing operations on a {@link Vehicle} data store. */
public interface VehicleRepository extends JpaRepository<Vehicle, UUID>, JpaSpecificationExecutor<Vehicle> {

    /** Checks if a vehicle with the specified VIN exists. */
    boolean existsByVin(String vin);

    /** Checks if a vehicle with the specified registration number exists. */
    boolean existsByRegistrationNumber(String registrationNumber);

    /** Checks if a vehicle has this parking space assigned as its location. */
    boolean existsByParkingLocation(String parkingLocation);

    /**
     * @param vehicleId
     * @return
     */
    @EntityGraph(attributePaths = {"images", "agency"})
    Optional<Vehicle> findWithImagesAndAgencyById(UUID vehicleId);
}
