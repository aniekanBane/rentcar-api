package com.rentcar.features.inventory.services;

import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rentcar.application.exceptions.ConflictException;
import com.rentcar.application.exceptions.NotFoundException;
import com.rentcar.application.exceptions.RuleViolationException;
import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleConstraint;
import com.rentcar.domain.inventory.VehicleImage;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.features.inventory.InventoryMapper;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;
import com.rentcar.features.inventory.models.VehicleDetailDto;
import com.rentcar.persistence.repositories.AgencyRepository;
import com.rentcar.persistence.repositories.VehicleRepository;
import com.rentcar.utils.StringUtil;

@Service
public class InventoryServiceImpl implements InventoryService {

    private final VehicleRepository vehicleRepository;
    private final AgencyRepository agencyRepository;

    public InventoryServiceImpl(VehicleRepository vehicleRepository, AgencyRepository agencyRepository) {
        this.vehicleRepository = vehicleRepository;
        this.agencyRepository = agencyRepository;
    }

    @Override
    @Transactional
    public VehicleDetailDto registerVehicle(RegisterVehicleCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        // 1. Create the entity
        var vehicle = new Vehicle(
                command.vin(),
                command.registrationNumber(),
                command.make(),
                command.model(),
                command.color(),
                command.year(),
                command.category(),
                command.dailyRate(),
                VehicleStatus.AVAILABLE);

        // 2. Optional additional and owned attributes
        vehicle.setKilometersDriven(command.kilometersDriven());
        vehicle.setRemainingFuel(command.remainingFuel());
        vehicle.setParkingLocation(command.parkingLocation());

        if (command.images().size() < VehicleConstraint.IMAGES_MIN_COUNT) {
            throw new RuleViolationException(InventoryErrorCode.INVALID_IMAGE_COUNT, "At least one image is required.");
        }

        var featuredImages =
                command.images().stream().filter(image -> image.isPrimary()).toList();
        if (featuredImages.size() > 1) {
            throw new RuleViolationException(
                    InventoryErrorCode.MULTIPLE_FEATURED_IMAGES, "Can only have one featured image.");
        }

        for (var ic : command.images()) {
            var vehicleImage = new VehicleImage(ic.location(), ic.altText());
            vehicle.addImage(vehicleImage);
        }

        if (!featuredImages.isEmpty()) {
            vehicle.setFeaturedImageLocation(featuredImages.get(0).location());
        }

        // 3. Persistence constraints checks
        if (vehicleRepository.existsByVin(vehicle.getVin())) {
            throw new ConflictException(InventoryErrorCode.VIN_CONFLICT, "A vehicle with the same VIN already exists.");
        }

        if (vehicleRepository.existsByRegistrationNumber(vehicle.getRegistrationNumber())) {
            throw new ConflictException(
                    InventoryErrorCode.REGISTRATION_NUMBER_CONFLICT,
                    "A vehicle with the same registration number already exists.");
        }

        if (!StringUtil.isNullOrBlank(vehicle.getParkingLocation())
                && vehicleRepository.existsByParkingLocation(vehicle.getParkingLocation())) {
            throw new ConflictException(
                    InventoryErrorCode.PARKING_LOCATION_CONFLICT,
                    "A vehicle with the same parking location already exists.");
        }

        // 4. Resolve associations
        if (command.agencyId() != null) {
            var agency = agencyRepository
                    .findById(command.agencyId())
                    .orElseThrow(() -> new NotFoundException(
                            InventoryErrorCode.AGENCY_NOT_FOUND, "The specified agency does not exist."));

            vehicle.setAgency(agency);
        }

        // 5. Persist the entity
        vehicle = vehicleRepository.save(vehicle);

        return InventoryMapper.toVehicleDetailDto(vehicle);
    }
}
