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
import org.jspecify.annotations.Nullable;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import net.datafaker.Faker;

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleConstraint;
import com.rentcar.domain.shared.MonetaryAmount;
import com.rentcar.features.inventory.api.RegisterVehicleRequest;
import com.rentcar.features.inventory.api.VehicleImageEntry;
import com.rentcar.features.inventory.models.AddVehicleImageCommand;
import com.rentcar.features.inventory.models.RegisterVehicleCommand;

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
                                gen -> gen.math()
                                        .bigDecimal()
                                        .range(BigDecimal.valueOf(20), BigDecimal.valueOf(57))
                                        .scale(MonetaryAmount.SCALE))
                        .generate(
                                When.is(VehicleCategory.SEDAN),
                                gen -> gen.math()
                                        .bigDecimal()
                                        .range(BigDecimal.valueOf(35), BigDecimal.valueOf(100))
                                        .scale(MonetaryAmount.SCALE))
                        .generate(
                                When.is(VehicleCategory.SUV),
                                gen -> gen.math()
                                        .bigDecimal()
                                        .range(BigDecimal.valueOf(58), BigDecimal.valueOf(300))
                                        .scale(MonetaryAmount.SCALE))
                        .generate(
                                When.is(VehicleCategory.UTILITY),
                                gen -> gen.math()
                                        .bigDecimal()
                                        .range(BigDecimal.valueOf(45), BigDecimal.valueOf(250))
                                        .scale(MonetaryAmount.SCALE))
                        .generate(
                                When.is(VehicleCategory.LUXURY),
                                gen -> gen.math()
                                        .bigDecimal()
                                        .range(BigDecimal.valueOf(220), BigDecimal.valueOf(500))
                                        .scale(MonetaryAmount.SCALE)))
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
                                gen -> gen.ints().range(20, 52).as(MonetaryAmount::valueOf))
                        .generate(
                                When.is(VehicleCategory.SEDAN),
                                gen -> gen.ints().range(36, 100).as(MonetaryAmount::valueOf))
                        .generate(
                                When.is(VehicleCategory.SUV),
                                gen -> gen.ints().range(58, 300).as(MonetaryAmount::valueOf))
                        .generate(
                                When.is(VehicleCategory.UTILITY),
                                gen -> gen.ints().range(45, 250).as(MonetaryAmount::valueOf))
                        .generate(
                                When.is(VehicleCategory.LUXURY),
                                gen -> gen.ints().range(220, 500).as(MonetaryAmount::valueOf)))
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
