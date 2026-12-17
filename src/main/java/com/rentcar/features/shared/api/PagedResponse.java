package com.rentcar.features.shared.api;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/**
 * Represents a paginated response containing a list of items and pagination information.
 *
 * @param <T> the type of items in the response
 * @param items the list of items in the current page
 * @param pagination the pagination information for the response
 */
public record PagedResponse<T>(List<T> items, PaginationInfo pagination) {

    public static <S, T> PagedResponse<T> of(Page<S> result, Function<S, T> map) {
        return of(result.map(map));
    }

    public static <T> PagedResponse<T> of(Page<T> result) {
        return new PagedResponse<>(
                result.getContent(),
                new PaginationInfo(result.getNumber() + 1, result.getSize(), result.getTotalElements()));
    }
}
