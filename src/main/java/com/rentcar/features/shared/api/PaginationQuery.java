package com.rentcar.features.shared.api;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.jspecify.annotations.Nullable;

import com.rentcar.features.shared.models.PageCriteria;

/**
 * Represents the query parameters for a paginated request.
 *
 * @param pageIndex the index (number) of the page to retrieve (1-based)
 * @param pageSize the number of items per page
 * @implNote The {@code pageIndex} is 1-based, meaning that the first page is represented by {@code pageIndex = 1}.
 */
public record PaginationQuery(
        @Nullable @Min(PageCriteria.MIN_PAGE_INDEX) Integer pageIndex,

        @Nullable @Max(PageCriteria.MAX_PAGE_SIZE) @Min(PageCriteria.MIN_PAGE_SIZE) Integer pageSize) {

    /** Constructs a {@link PaginationQuery} instance with default values. */
    public PaginationQuery() {
        this(PageCriteria.MIN_PAGE_INDEX, PageCriteria.DEFAULT_PAGE_SIZE);
    }
}
