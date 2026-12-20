package com.rentcar.features.inventory;

import java.time.Clock;
import java.time.Year;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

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

import com.rentcar.domain.inventory.VehicleCategory;
import com.rentcar.domain.inventory.VehicleConstraint;
import com.rentcar.features.inventory.api.SearchVehiclesQuery;
import com.rentcar.features.inventory.models.VehicleSortBy;
import com.rentcar.objectfactories.InventoryTestFactory;

import static org.assertj.core.api.Assertions.assertThat;

/** Validation unit test suite for {@link SearchVehiclesQuery}. */
class SearchVehiclesQueryTests {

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

    private static Set<ConstraintViolation<SearchVehiclesQuery>> validate(SearchVehiclesQuery query) {
        return validator.validate(query);
    }

    @Test
    void validPopulatedQueryShouldHaveNoViolations() {
        var query = InventoryTestFactory.validSearchVehiclesQuery();

        assertThat(validate(query)).isEmpty();
    }

    @Test
    void emptyQueryShouldHaveNoViolationsAndDefaultSortBy() {
        var query = SearchVehiclesQuery.builder().build();

        assertThat(query.sortBy()).isEqualTo(VehicleSortBy.DEFAULT);
        assertThat(validate(query)).isEmpty();
    }

    @Test
    void searchExceedingMaxLengthShouldFailValidation() {
        var query = SearchVehiclesQuery.builder().search("a".repeat(25)).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("search");
    }

    @Test
    void minYearBelowMinValueShouldFailValidation() {
        var query = SearchVehiclesQuery.builder()
                .minYear(VehicleConstraint.YEAR_MIN_VALUE - 1)
                .build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("minYear");
    }

    @Test
    void minYearInFutureShouldFailValidation() {
        int nextYear = Year.now(Clock.systemUTC()).getValue() + 1;
        var query = SearchVehiclesQuery.builder().minYear(nextYear).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("minYear");
    }

    @Test
    void maxYearAllowingNextYearShouldPassValidation() {
        int nextYear = Year.now(Clock.systemUTC()).getValue() + 1;
        var query = SearchVehiclesQuery.builder().maxYear(nextYear).build();

        assertThat(validate(query)).isEmpty();
    }

    @Test
    void maxYearBeyondNextYearShouldFailValidation() {
        int twoYearsAhead = Year.now(Clock.systemUTC()).getValue() + 2;
        var query = SearchVehiclesQuery.builder().maxYear(twoYearsAhead).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("maxYear");
    }

    @Test
    @SuppressWarnings("null")
    void minYearGreaterThanMaxYearShouldFailValidation() {
        var query = SearchVehiclesQuery.builder().minYear(2024).maxYear(2022).build();

        assertThat(validate(query))
                .extracting(ConstraintViolation::getMessage)
                .contains("minYear must not be greater than maxYear");
    }

    @Test
    void equalMinAndMaxYearShouldPassValidation() {
        var query = SearchVehiclesQuery.builder().minYear(2023).maxYear(2023).build();

        assertThat(validate(query)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void nonPositiveDailyRatesShouldFailValidation(int rate) {
        var minQuery = SearchVehiclesQuery.builder().minDailyRate(rate).build();
        var maxQuery = SearchVehiclesQuery.builder().maxDailyRate(rate).build();

        assertThat(validate(minQuery))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("minDailyRate");
        assertThat(validate(maxQuery))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("maxDailyRate");
    }

    @Test
    @SuppressWarnings("null")
    void minDailyRateGreaterThanMaxDailyRateShouldFailValidation() {
        var query = SearchVehiclesQuery.builder()
                .minDailyRate(150)
                .maxDailyRate(100)
                .build();

        assertThat(validate(query))
                .extracting(ConstraintViolation::getMessage)
                .contains("minDailyRate must not be greater than maxDailyRate");
    }

    @Test
    void negativeMaxKilometersDrivenShouldFailValidation() {
        var query = SearchVehiclesQuery.builder().maxKilometersDriven(-1).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("maxKilometersDriven");
    }

    @Test
    void zeroMaxKilometersDrivenShouldPassValidation() {
        var query = SearchVehiclesQuery.builder().maxKilometersDriven(0).build();

        assertThat(validate(query)).isEmpty();
    }

    @Test
    void categoriesExceedingMaxSizeShouldFailValidation() {
        var categories = Collections.nCopies(SearchVehiclesQuery.CATEGORIES_MAX_SIZE + 1, VehicleCategory.SEDAN);
        var query = SearchVehiclesQuery.builder().categories(categories).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("categories");
    }

    @Test
    void categoriesContainingNullElementShouldFailValidation() {
        var query = SearchVehiclesQuery.builder()
                .categories(Arrays.asList(VehicleCategory.SEDAN, null))
                .build();

        assertThat(validate(query)).isNotEmpty();
    }

    @Test
    void makesExceedingMaxSizeShouldFailValidation() {
        var makes = Collections.nCopies(SearchVehiclesQuery.MAKES_MAX_SIZE + 1, "Toyota");
        var query = SearchVehiclesQuery.builder().makes(makes).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("makes");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankOrNullMakeElementShouldFailValidation(String make) {
        var query = SearchVehiclesQuery.builder().makes(Arrays.asList(make)).build();

        assertThat(validate(query)).isNotEmpty();
    }

    @Test
    void modelsExceedingMaxSizeShouldFailValidation() {
        var models = Collections.nCopies(SearchVehiclesQuery.MODELS_MAX_SIZE + 1, "Corolla");
        var query = SearchVehiclesQuery.builder().models(models).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("models");
    }

    @Test
    void colorsExceedingMaxSizeShouldFailValidation() {
        var colors = Collections.nCopies(SearchVehiclesQuery.COLORS_MAX_SIZE + 1, "Black");
        var query = SearchVehiclesQuery.builder().colors(colors).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("colors");
    }

    @Test
    void oversizedMakeModelOrColorElementShouldFailValidation() {
        var badMake = SearchVehiclesQuery.builder()
                .makes(List.of("a".repeat(VehicleConstraint.MAKE_MAX_LENGTH + 1)))
                .build();
        var badModel = SearchVehiclesQuery.builder()
                .models(List.of("a".repeat(VehicleConstraint.MODEL_MAX_LENGTH + 1)))
                .build();
        var badColor = SearchVehiclesQuery.builder()
                .colors(List.of("a".repeat(VehicleConstraint.COLOR_MAX_LENGTH + 1)))
                .build();

        assertThat(validate(badMake)).isNotEmpty();
        assertThat(validate(badModel)).isNotEmpty();
        assertThat(validate(badColor)).isNotEmpty();
    }
}
