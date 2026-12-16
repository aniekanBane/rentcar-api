package com.rentcar.features.inventory;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.domain.inventory.VehicleConstraint;
import com.rentcar.domain.inventory.VehicleImage;
import com.rentcar.features.inventory.api.RegisterVehicleRequest;
import com.rentcar.features.inventory.api.VehicleImageEntry;
import com.rentcar.objectfactories.InventoryTestFactory;

import static org.assertj.core.api.Assertions.assertThat;

/** Validation unit test suite for {@link RegisterVehicleRequest}. */
class RegisterVehicleRequestTests {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidatorFactory() {
        validatorFactory.close();
    }

    private static Set<ConstraintViolation<RegisterVehicleRequest>> validate(RegisterVehicleRequest request) {
        return validator.validate(request);
    }

    @Test
    void shouldPassValidationWhenAllFieldsAreValid() {
        var request = InventoryTestFactory.validRegisterVehicleRequest(UUID.randomUUID());

        assertThat(validate(request)).isEmpty();
    }

    @Test
    void shouldPassValidationWhenVinIsLowercaseAndOptionalFieldsAreNull() {
        var base = InventoryTestFactory.validRegisterVehicleRequest();
        var request = base.toBuilder()
                .vin(base.vin().toLowerCase(Locale.ROOT))
                .year(Year.now(Clock.systemUTC()).getValue() + 1)
                .kilometersDriven(null)
                .remainingFuel(null)
                .parkingLocation(null)
                .agencyId(null)
                .build();

        assertThat(request.images()).isNotEmpty();
        assertThat(validate(request)).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "SHORT", "1HGCM82633A00435I", "1HGCM82633A0043529"})
    void shouldFailValidationWhenVinIsInvalid(String invalidVin) {
        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .vin(invalidVin)
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("vin");
    }

    @Test
    void shouldFailValidationWhenRequiredStringsAreBlankOrTooLong() {
        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .registrationNumber("X".repeat(VehicleConstraint.REG_NUM_MAX_LENGTH + 1))
                .make(" ")
                .model("M".repeat(VehicleConstraint.MODEL_MAX_LENGTH + 1))
                .color("")
                .parkingLocation("P".repeat(VehicleConstraint.PARKING_LOCATION_MAX_LENGTH + 1))
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("registrationNumber", "make", "model", "color", "parkingLocation");
    }

    @Test
    void shouldFailValidationWhenYearIsBelowMinimum() {
        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .year(VehicleConstraint.YEAR_MIN_VALUE - 1)
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("year");
    }

    @Test
    void shouldFailValidationWhenYearExceedsNextYear() {
        int tooFutureYear = Year.now(Clock.systemUTC()).getValue() + 2;
        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .year(tooFutureYear)
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("year");
    }

    @Test
    void shouldFailValidationWhenCategoryOrDailyBaseRateIsInvalid() {
        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .category(null)
                .dailyBaseRate(BigDecimal.ZERO)
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("category", "dailyBaseRate");
    }

    @Test
    void shouldFailValidationWhenDailyBaseRateIsNull() {
        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .dailyBaseRate(null)
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("dailyBaseRate");
    }

    @Test
    void shouldFailValidationWhenKilometersOrFuelAreNegative() {
        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .kilometersDriven(-0.1)
                .remainingFuel(-1.0)
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("kilometersDriven", "remainingFuel");
    }

    @Test
    void shouldFailValidationWhenImagesIsEmptyOrNull() {
        var emptyImagesRequest = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .images(List.of())
                .build();

        var nullImagesRequest = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .images(null)
                .build();

        assertThat(nullImagesRequest.images()).isEmpty();
        assertThat(validate(emptyImagesRequest))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("images");
        assertThat(validate(nullImagesRequest))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("images");
    }

    @Test
    void shouldFailValidationWhenImagesExceedMaxCount() {
        var images = new ArrayList<VehicleImageEntry>(VehicleConstraint.IMAGES_MAX_COUNT + 1);
        for (int i = 0; i <= VehicleConstraint.IMAGES_MAX_COUNT; i++) {
            images.add(InventoryTestFactory.vehicleImageEntry());
        }

        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .images(images)
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("images");
    }

    @Test
    void shouldFailValidationWhenImagesContainsNullElement() {
        var images = new ArrayList<VehicleImageEntry>();
        images.add(null);

        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .images(images)
                .build();

        assertThat(validate(request))
                .anySatisfy(v -> assertThat(v.getPropertyPath().toString()).startsWith("images"));
    }

    @Test
    void shouldCascadeValidationToVehicleImageEntries() {
        var invalidImage = InventoryTestFactory.primaryVehicleImageEntry().toBuilder()
                .location(null)
                .altText("A".repeat(VehicleImage.ALT_TEXT_MAX_LENGTH + 1))
                .build();

        var request = InventoryTestFactory.validRegisterVehicleRequest().toBuilder()
                .images(List.of(invalidImage))
                .build();

        assertThat(validate(request))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("images[0].location", "images[0].altText");
    }
}
