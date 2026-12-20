package com.rentcar.objectfactories;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;

import org.instancio.Assign;
import org.instancio.Instancio;
import org.instancio.Model;
import org.instancio.Select;
import org.instancio.When;
import org.instancio.generator.GeneratorSpec;
import org.instancio.generators.Generators;
import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import net.datafaker.Faker;

import com.rentcar.domain.inventory.Vehicle;
import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleConstraint;
import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.domain.organization.Agency;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.api.RegisterVehicleRequest;
import com.rentcar.features.inventory.api.SearchVehiclesQuery;
import com.rentcar.features.inventory.api.VehicleImageEntry;
import com.rentcar.features.inventory.models.AddVehicleImageCommand;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;
import com.rentcar.features.inventory.models.VehicleSortBy;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class InventoryTestFactory {

    private static final Faker FAKER = new Faker(Locale.FRANCE);

    public static RegisterVehicleRequest validRegisterVehicleRequest(UUID agencyId) {
        return Instancio.create(registerVehicleRequestModel(agencyId));
    }

    public static RegisterVehicleRequest validRegisterVehicleRequest() {
        return Instancio.create(registerVehicleRequestModel(null));
    }

    @SuppressWarnings("null")
    public static Model<RegisterVehicleRequest> registerVehicleRequestModel(@Nullable UUID agencyId) {
        return Instancio.of(RegisterVehicleRequest.class)
                .supply(
                        Select.field(RegisterVehicleRequest::vin),
                        () -> FAKER.vehicle().vin())
                .supply(
                        Select.field(RegisterVehicleRequest::registrationNumber),
                        () -> FAKER.vehicle().licensePlate())
                .supply(
                        Select.field(RegisterVehicleRequest::make),
                        () -> FAKER.vehicle().make())
                .supply(
                        Select.field(RegisterVehicleRequest::model),
                        () -> FAKER.vehicle().model())
                .supply(
                        Select.field(RegisterVehicleRequest::color),
                        () -> FAKER.color().name())
                .generate(
                        Select.field(RegisterVehicleRequest::year),
                        gen -> gen.ints().range(2000, 2025))
                .assign(Assign.given(
                                Select.field(RegisterVehicleRequest::category),
                                Select.field(RegisterVehicleRequest::dailyBaseRate))
                        .generate(
                                When.is(VehicleCategory.CITY_CAR),
                                gen -> generateDailyBaseRate(gen, VehicleCategory.CITY_CAR))
                        .generate(
                                When.is(VehicleCategory.SEDAN),
                                gen -> generateDailyBaseRate(gen, VehicleCategory.SEDAN))
                        .generate(When.is(VehicleCategory.SUV), gen -> generateDailyBaseRate(gen, VehicleCategory.SUV))
                        .generate(
                                When.is(VehicleCategory.UTILITY),
                                gen -> generateDailyBaseRate(gen, VehicleCategory.UTILITY))
                        .generate(
                                When.is(VehicleCategory.LUXURY),
                                gen -> generateDailyBaseRate(gen, VehicleCategory.LUXURY)))
                .generate(
                        Select.field(RegisterVehicleRequest::kilometersDriven),
                        gen -> gen.doubles().range(0.0, 200000.0).nullable())
                .generate(
                        Select.field(RegisterVehicleRequest::remainingFuel),
                        gen -> gen.doubles().range(0.0, 100.0).nullable())
                .supply(Select.field(RegisterVehicleRequest::parkingLocation), () -> validParkingLocation())
                .set(Select.field(RegisterVehicleRequest::agencyId), agencyId)
                .supply(
                        Select.field(RegisterVehicleRequest::images),
                        () -> generateImages(
                                InventoryTestFactory::primaryVehicleImageEntry, vehicleImageEntryModel(false)))
                .toModel();
    }

    public static VehicleImageEntry primaryVehicleImageEntry() {
        return Instancio.create(vehicleImageEntryModel(true));
    }

    public static VehicleImageEntry vehicleImageEntry() {
        return Instancio.create(vehicleImageEntryModel(false));
    }

    @SuppressWarnings("null")
    public static Model<VehicleImageEntry> vehicleImageEntryModel(boolean isPrimary) {
        return Instancio.of(VehicleImageEntry.class)
                .set(Select.field(VehicleImageEntry::isPrimary), isPrimary)
                .supply(
                        Select.field(VehicleImageEntry::location),
                        () -> FAKER.internet().image())
                .supply(
                        Select.field(VehicleImageEntry::altText),
                        () -> FAKER.lorem().sentence(5))
                .toModel();
    }

    public static RegisterVehicleCommand validRegisterVehicleCommand(UUID agencyId) {
        return Instancio.create(registerVehicleCommandModel(agencyId));
    }

    public static RegisterVehicleCommand validRegisterVehicleCommand() {
        return Instancio.create(registerVehicleCommandModel(null));
    }

    @SuppressWarnings("null")
    public static Model<RegisterVehicleCommand> registerVehicleCommandModel(@Nullable UUID agencyId) {
        return Instancio.of(RegisterVehicleCommand.class)
                .supply(
                        Select.field(RegisterVehicleCommand::vin),
                        () -> FAKER.vehicle().vin())
                .supply(
                        Select.field(RegisterVehicleCommand::registrationNumber),
                        () -> FAKER.vehicle().licensePlate())
                .supply(
                        Select.field(RegisterVehicleCommand::make),
                        () -> FAKER.vehicle().make())
                .supply(
                        Select.field(RegisterVehicleCommand::model),
                        () -> FAKER.vehicle().model())
                .supply(
                        Select.field(RegisterVehicleCommand::color),
                        () -> FAKER.color().name())
                .generate(
                        Select.field(RegisterVehicleCommand::year),
                        gen -> gen.ints().range(2000, 2025))
                .assign(Assign.given(
                                Select.field(RegisterVehicleCommand::category),
                                Select.field(RegisterVehicleCommand::dailyRate))
                        .generate(
                                When.is(VehicleCategory.CITY_CAR),
                                gen -> generateDailyRate(gen, VehicleCategory.CITY_CAR))
                        .generate(When.is(VehicleCategory.SEDAN), gen -> generateDailyRate(gen, VehicleCategory.SEDAN))
                        .generate(When.is(VehicleCategory.SUV), gen -> generateDailyRate(gen, VehicleCategory.SUV))
                        .generate(
                                When.is(VehicleCategory.UTILITY),
                                gen -> generateDailyRate(gen, VehicleCategory.UTILITY))
                        .generate(
                                When.is(VehicleCategory.LUXURY), gen -> generateDailyRate(gen, VehicleCategory.LUXURY)))
                .generate(
                        Select.field(RegisterVehicleCommand::kilometersDriven),
                        gen -> gen.doubles().range(0.0, 200000.0).nullable())
                .generate(
                        Select.field(RegisterVehicleCommand::remainingFuel),
                        gen -> gen.doubles().range(0.0, 100.0).nullable())
                .supply(Select.field(RegisterVehicleCommand::parkingLocation), () -> validParkingLocation())
                .set(Select.field(RegisterVehicleCommand::agencyId), agencyId)
                .supply(
                        Select.field(RegisterVehicleCommand::images),
                        () -> generateImages(
                                InventoryTestFactory::primaryAddVehicleImageCommand,
                                addVehicleImageCommandModel(false)))
                .toModel();
    }

    public static AddVehicleImageCommand primaryAddVehicleImageCommand() {
        return Instancio.create(addVehicleImageCommandModel(true));
    }

    public static AddVehicleImageCommand addVehicleImageCommand() {
        return Instancio.create(addVehicleImageCommandModel(false));
    }

    @SuppressWarnings("null")
    public static Model<AddVehicleImageCommand> addVehicleImageCommandModel(boolean isPrimary) {
        return Instancio.of(AddVehicleImageCommand.class)
                .set(Select.field(AddVehicleImageCommand::isPrimary), isPrimary)
                .supply(
                        Select.field(AddVehicleImageCommand::location),
                        () -> FAKER.internet().image())
                .supply(
                        Select.field(AddVehicleImageCommand::altText),
                        () -> FAKER.lorem().sentence(5))
                .toModel();
    }

    public static String validParkingLocation() {
        return FAKER.regexify("[A-Z][A-Z0-9]?-[A-Z0-9]{2,3}");
    }

    private static GeneratorSpec<BigDecimal> generateDailyBaseRate(Generators gen, VehicleCategory category) {
        var bounds = dailyRateBounds(category);
        return gen.math()
                .bigDecimal()
                .range(BigDecimal.valueOf(bounds.min()), BigDecimal.valueOf(bounds.max()))
                .scale(MonetaryAmount.SCALE);
    }

    @SuppressWarnings("null")
    private static GeneratorSpec<MonetaryAmount> generateDailyRate(Generators gen, VehicleCategory category) {
        var bounds = dailyRateBounds(category);
        return gen.ints().range(bounds.min(), bounds.max()).as(MonetaryAmount::valueOf);
    }

    private static RateBounds dailyRateBounds(VehicleCategory category) {
        return switch (category) {
            case CITY_CAR -> new RateBounds(20, 57);
            case SEDAN -> new RateBounds(35, 100);
            case SUV -> new RateBounds(58, 300);
            case UTILITY -> new RateBounds(65, 250);
            case LUXURY -> new RateBounds(220, 500);
        };
    }

    private record RateBounds(int min, int max) {}

    public static Vehicle validVehicle() {
        return vehicleBuilder().build();
    }

    public static Vehicle validVehicle(VehicleStatus status) {
        return vehicleBuilder().status(status).build();
    }

    public static VehicleBuilder vehicleBuilder() {
        return new VehicleBuilder();
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static final class VehicleBuilder {

        private String vin = "1HGCM82633A000001";
        private String registrationNumber = "AB-001-CD";
        private String make = "Toyota";
        private String model = "Corolla";
        private String color = "Silver";
        private int year = 2022;
        private VehicleCategory category = VehicleCategory.SEDAN;
        private MonetaryAmount dailyBaseRate = MonetaryAmount.valueOf(50);
        private VehicleStatus status = VehicleStatus.AVAILABLE;
        private @Nullable Double kilometersDriven = 15_000.0;
        private @Nullable Double remainingFuel = 1.0;
        private @Nullable String parkingLocation = null;
        private @Nullable Agency agency = null;

        public VehicleBuilder useSeed(int seed) {
            seed = Math.abs(seed);

            this.vin = "1HGCM82633A" + String.format("%06d", seed % 1_000_000);
            this.registrationNumber = "AA-" + String.format("%05d", seed % 100_000);
            this.parkingLocation = "P" + String.format("%03d", seed % 1_000);

            return this;
        }

        public VehicleBuilder vin(String vin) {
            this.vin = vin;
            return this;
        }

        public VehicleBuilder registrationNumber(String registrationNumber) {
            this.registrationNumber = registrationNumber;
            return this;
        }

        public VehicleBuilder make(String make) {
            this.make = make;
            return this;
        }

        public VehicleBuilder model(String model) {
            this.model = model;
            return this;
        }

        public VehicleBuilder color(String color) {
            this.color = color;
            return this;
        }

        public VehicleBuilder year(int year) {
            this.year = year;
            return this;
        }

        public VehicleBuilder category(VehicleCategory category) {
            this.category = category;
            return this;
        }

        public VehicleBuilder dailyBaseRate(MonetaryAmount dailyBaseRate) {
            this.dailyBaseRate = dailyBaseRate;
            return this;
        }

        public VehicleBuilder dailyBaseRate(int dailyBaseRate) {
            this.dailyBaseRate = MonetaryAmount.valueOf(dailyBaseRate);
            return this;
        }

        public VehicleBuilder status(VehicleStatus status) {
            this.status = status;
            return this;
        }

        public VehicleBuilder kilometersDriven(@Nullable Double kilometersDriven) {
            this.kilometersDriven = kilometersDriven;
            return this;
        }

        public VehicleBuilder remainingFuel(@Nullable Double remainingFuel) {
            this.remainingFuel = remainingFuel;
            return this;
        }

        public VehicleBuilder parkingLocation(@Nullable String parkingLocation) {
            this.parkingLocation = parkingLocation;
            return this;
        }

        public VehicleBuilder agency(@Nullable Agency agency) {
            this.agency = agency;
            return this;
        }

        public Vehicle build() {
            var vehicle =
                    new Vehicle(vin, registrationNumber, make, model, color, year, category, dailyBaseRate, status);
            vehicle.setKilometersDriven(kilometersDriven);
            vehicle.setRemainingFuel(remainingFuel);
            vehicle.setParkingLocation(parkingLocation);
            if (agency != null) {
                vehicle.setAgency(agency);
            }
            return vehicle;
        }
    }

    public static SearchVehiclesQuery validSearchVehiclesQuery() {
        int minYear = FAKER.number().numberBetween(VehicleConstraint.YEAR_MIN_VALUE, 2020);
        int maxYear = FAKER.number().numberBetween(minYear, 2026);
        int minRate = FAKER.number().numberBetween(20, 80);
        int maxRate = FAKER.number().numberBetween(minRate, 500);

        return SearchVehiclesQuery.builder()
                .sortBy(VehicleSortBy.DEFAULT)
                .search(FAKER.vehicle().make())
                .minYear(minYear)
                .maxYear(maxYear)
                .minDailyRate(minRate)
                .maxDailyRate(maxRate)
                .maxKilometersDriven(FAKER.number().numberBetween(10_000, 150_000))
                .categories(List.of(VehicleCategory.SEDAN, VehicleCategory.SUV))
                .makes(List.of(FAKER.vehicle().make()))
                .models(List.of(FAKER.vehicle().model()))
                .colors(List.of(FAKER.vehicle().color()))
                .build();
    }

    private static <T> List<T> generateImages(Supplier<T> primarySupplier, Model<T> nonPrimaryModel) {
        int count = FAKER.number()
                .numberBetween(VehicleConstraint.IMAGES_MIN_COUNT, VehicleConstraint.IMAGES_MAX_COUNT + 1);
        var images = new ArrayList<T>(count);
        if (FAKER.bool().bool()) {
            images.add(primarySupplier.get());
            count--;
        }

        if (count > 0) {
            images.addAll(Instancio.ofList(nonPrimaryModel).size(count).create());
        }

        return images;
    }
}
