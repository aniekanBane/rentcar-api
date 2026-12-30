package com.rentcar.features.inventory;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.rentcar.domain.inventory.VehicleStatus;
import com.rentcar.features.inventory.api.ListVehiclesQuery;
import com.rentcar.features.inventory.api.VehicleFilterQuery;
import com.rentcar.features.inventory.models.VehicleSortBy;
import com.rentcar.testsupport.AbstractValidationTests;

import static org.assertj.core.api.Assertions.assertThat;

/** Validation unit test suite for {@link ListVehiclesQuery}. */
class ListVehiclesQueryTests extends AbstractValidationTests {

    @Test
    void emptyQueryShouldHaveNoViolationsAndDefaultSortBy() {
        var query = ListVehiclesQuery.builder().build();

        assertThat(query.sortBy()).isEqualTo(VehicleSortBy.DEFAULT);
        assertThat(validate(query)).isEmpty();
    }

    @Test
    void validStatusesAndAgenciesShouldPassValidation() {
        var query = ListVehiclesQuery.builder()
                .statuses(List.of(VehicleStatus.AVAILABLE, VehicleStatus.MAINTENANCE))
                .agencies(List.of(UUID.randomUUID(), UUID.randomUUID()))
                .build();

        assertThat(validate(query)).isEmpty();
    }

    @Test
    void statusesExceedingMaxSizeShouldFailValidation() {
        var statuses = Collections.nCopies(ListVehiclesQuery.STATUSES_MAX_SIZE + 1, VehicleStatus.AVAILABLE);
        var query = ListVehiclesQuery.builder().statuses(statuses).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("statuses");
    }

    @Test
    void statusesContainingNullElementShouldFailValidation() {
        var query = ListVehiclesQuery.builder()
                .statuses(Collections.singletonList(null))
                .build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .anyMatch(path -> path.startsWith("statuses"));
    }

    @Test
    void agenciesExceedingMaxSizeShouldFailValidation() {
        var agencies = Collections.nCopies(ListVehiclesQuery.AGENCIES_MAX_SIZE + 1, UUID.randomUUID());
        var query = ListVehiclesQuery.builder().agencies(agencies).build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("agencies");
    }

    @Test
    void agenciesContainingNullElementShouldFailValidation() {
        var query = ListVehiclesQuery.builder()
                .agencies(Collections.singletonList(null))
                .build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .anyMatch(path -> path.startsWith("agencies"));
    }

    @Test
    void sharedFilterConstraintsAndRangesShouldBeEnforced() {
        var query = ListVehiclesQuery.builder()
                .search("a".repeat(VehicleFilterQuery.SEARCH_MAX_LENGTH + 1))
                .minYear(2024)
                .maxYear(2022)
                .minDailyRate(100)
                .maxDailyRate(50)
                .build();

        assertThat(validate(query))
                .extracting(v -> v.getPropertyPath().toString())
                .contains("search", "yearRangeValid", "dailyRateRangeValid");
    }
}
