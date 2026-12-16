package com.rentcar.features.inventory;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.rentcar.domain.inventory.VehicleImage;
import com.rentcar.features.inventory.api.VehicleImageEntry;
import com.rentcar.objectfactories.InventoryTestFactory;

import static org.assertj.core.api.Assertions.assertThat;

/** Validation unit test suite for {@link VehicleImageEntry}. */
class VehicleImageEntryTests {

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

    private static Set<ConstraintViolation<VehicleImageEntry>> validate(VehicleImageEntry entry) {
        return validator.validate(entry);
    }

    @Test
    void shouldPassValidationWhenAllFieldsAreValid() {
        assertThat(validate(InventoryTestFactory.primaryVehicleImageEntry())).isEmpty();
        assertThat(validate(InventoryTestFactory.vehicleImageEntry())).isEmpty();
    }

    @Test
    void shouldPassValidationWhenAltTextIsNull() {
        var entry = InventoryTestFactory.vehicleImageEntry().toBuilder()
                .altText(null)
                .build();

        assertThat(validate(entry)).isEmpty();
    }

    @Test
    void shouldPassValidationWhenFieldsAreAtMaxLength() {
        var entry = InventoryTestFactory.primaryVehicleImageEntry().toBuilder()
                .location("L".repeat(VehicleImage.LOCATION_MAX_LENGTH))
                .altText("A".repeat(VehicleImage.ALT_TEXT_MAX_LENGTH))
                .build();

        assertThat(validate(entry)).isEmpty();
    }

    @Test
    void shouldFailValidationWhenLocationIsNull() {
        var entry = InventoryTestFactory.primaryVehicleImageEntry().toBuilder()
                .location(null)
                .build();

        assertThat(validate(entry))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("location");
    }

    @Test
    void shouldFailValidationWhenLocationExceedsMaxLength() {
        var entry = InventoryTestFactory.vehicleImageEntry().toBuilder()
                .location("L".repeat(VehicleImage.LOCATION_MAX_LENGTH + 1))
                .build();

        assertThat(validate(entry))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("location");
    }

    @Test
    void shouldFailValidationWhenAltTextExceedsMaxLength() {
        var entry = InventoryTestFactory.vehicleImageEntry().toBuilder()
                .altText("A".repeat(VehicleImage.ALT_TEXT_MAX_LENGTH + 1))
                .build();

        assertThat(validate(entry))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactly("altText");
    }

    @Test
    void shouldFailValidationWhenBothLocationAndAltTextAreInvalid() {
        var entry = InventoryTestFactory.primaryVehicleImageEntry().toBuilder()
                .location(null)
                .altText("A".repeat(VehicleImage.ALT_TEXT_MAX_LENGTH + 1))
                .build();

        assertThat(validate(entry))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("location", "altText");
    }
}
