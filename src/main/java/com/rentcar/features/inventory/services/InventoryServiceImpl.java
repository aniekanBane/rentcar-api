package com.rentcar.features.inventory.services;

import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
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
import com.rentcar.features.inventory.models.VehicleDto;
import com.rentcar.features.inventory.models.VehicleListFilter;
import com.rentcar.features.inventory.models.VehicleSortBy;
import com.rentcar.features.inventory.models.VehicleSummaryView;
import com.rentcar.features.shared.models.PageCriteria;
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
    public VehicleDto registerVehicle(RegisterVehicleCommand command) {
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

        return InventoryMapper.toVehicleDto(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleDto getVehicle(UUID vehicleId) {
        Objects.requireNonNull(vehicleId, "vehicle id must not be null.");

        return vehicleRepository
                .findWithImagesAndAgencyById(vehicleId)
                .map(InventoryMapper::toVehicleDto)
                .orElseThrow(() -> new NotFoundException(
                        InventoryErrorCode.VEHICLE_NOT_FOUND, "The specified vehicle does not exist."));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<VehicleSummaryView> listVehicles(VehicleListFilter filter, PageCriteria pageCriteria) {
        Objects.requireNonNull(filter, "filter must not be null");
        Objects.requireNonNull(pageCriteria, "pageCriteria must not be null");

        var sortBy = mapSort(filter.sortBy());
        var pageable = pageCriteria.toPageable(sortBy);

        return vehicleRepository.findBy(
                VehicleSpecification.matches(filter),
                q -> q.as(VehicleSummaryView.class).page(pageable));
    }

    @SuppressWarnings("null")
    private Sort mapSort(VehicleSortBy sortBy) {
        return switch (sortBy) {
            case DAILY_RATE_ASC -> Sort.by(Vehicle::getDailyBaseRate).ascending();
            case DAILY_RATE_DESC -> Sort.by(Vehicle::getDailyBaseRate).descending();
            case YEAR_ASC -> Sort.by(Vehicle::getYear).ascending();
            case YEAR_DESC -> Sort.by(Vehicle::getYear).descending();
            case KILOMETRAGE_ASC -> Sort.by(Vehicle::getKilometersDriven).ascending();
            case KILOMETRAGE_DESC -> Sort.by(Vehicle::getKilometersDriven).descending();
            case DEFAULT -> Sort.by(Vehicle::getLastModifiedAt).descending().and(Sort.by(Vehicle::getId));
        };
    }
}
