package com.rentcar.features.shared.models;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Represents pagination criteria for retrieving a subset of data from a larger collection.
 *
 * @param pageIndex the index of the page to retrieve (1-based)
 * @param pageSize the number of items per page
 */
public record PageCriteria(int pageIndex, int pageSize) {

    public static final int MIN_PAGE_INDEX = 1;
    public static final int MIN_PAGE_SIZE = 5;
    public static final int MAX_PAGE_SIZE = 50;
    public static final int DEFAULT_PAGE_SIZE = 10;

    public PageCriteria {
        pageIndex = Math.max(MIN_PAGE_INDEX, pageIndex);
        pageSize = Math.clamp(pageSize, MIN_PAGE_SIZE, MAX_PAGE_SIZE);
    }

    /**
     * Creates a new instance of {@link PageCriteria} with default values.
     *
     * <p>The default page index is {@value #MIN_PAGE_INDEX} and the default page size is {@value #DEFAULT_PAGE_SIZE}.
     */
    public PageCriteria() {
        this(MIN_PAGE_INDEX, DEFAULT_PAGE_SIZE);
    }

    /**
     * Converts this {@link PageCriteria} to a {@link Pageable} object with the specified {@link Sort}.
     *
     * @param sort the sorting criteria to apply to the pageable
     * @return a {@link Pageable} object representing the pagination and sorting criteria
     */
    public Pageable toPageable(Sort sort) {
        return PageRequest.of(pageIndex - 1, pageSize, sort);
    }
}
