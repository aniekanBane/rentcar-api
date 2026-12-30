package com.rentcar.features.shared;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.rentcar.features.shared.api.PaginationQuery;
import com.rentcar.features.shared.models.PageCriteria;

import static org.assertj.core.api.Assertions.assertThat;

/** Validation and unit test suite for {@link PaginationQuery}. */
class PaginationQueryTests {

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

    private static Set<ConstraintViolation<PaginationQuery>> validate(PaginationQuery query) {
        return validator.validate(query);
    }

    @Test
    void noArgsConstructorShouldUseDefaultsAndPassValidation() {
        // Act
        var query = new PaginationQuery();

        // Assert
        assertThat(query.pageIndex()).isEqualTo(PageCriteria.MIN_PAGE_INDEX);
        assertThat(query.pageSize()).isEqualTo(PageCriteria.DEFAULT_PAGE_SIZE);
        assertThat(validate(query)).isEmpty();
    }

    @Test
    void shouldPassValidationWhenFieldsAreNull() {
        // Act
        var query = new PaginationQuery(null, null);

        // Assert
        assertThat(validate(query)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {PageCriteria.MIN_PAGE_SIZE, PageCriteria.DEFAULT_PAGE_SIZE, PageCriteria.MAX_PAGE_SIZE})
    void shouldPassValidationWhenPageIndexAndPageSizeAreAtValidBoundaries(int validPageSize) {
        // Act
        var query = new PaginationQuery(PageCriteria.MIN_PAGE_INDEX, validPageSize);

        // Assert
        assertThat(validate(query)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(ints = {PageCriteria.MIN_PAGE_INDEX - 1, -1})
    void shouldFailValidationWhenPageIndexIsBelowMinimum(int invalidPageIndex) {
        // Act
        var query = new PaginationQuery(invalidPageIndex, PageCriteria.DEFAULT_PAGE_SIZE);

        // Assert
        assertThat(validate(query))
                .singleElement()
                .extracting(v -> v.getPropertyPath().toString())
                .isEqualTo("pageIndex");
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, PageCriteria.MIN_PAGE_SIZE - 1, PageCriteria.MAX_PAGE_SIZE + 1, 100})
    void shouldFailValidationWhenPageSizeIsOutOfBounds(int invalidPageSize) {
        // Act
        var query = new PaginationQuery(PageCriteria.MIN_PAGE_INDEX, invalidPageSize);

        // Assert
        assertThat(validate(query))
                .singleElement()
                .extracting(v -> v.getPropertyPath().toString())
                .isEqualTo("pageSize");
    }
}
