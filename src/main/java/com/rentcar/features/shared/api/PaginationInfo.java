package com.rentcar.features.shared.api;

/**
 * Represents pagination information for a paginated response.
 *
 * @param pageNumber the current page number (1-based index)
 * @param pageSize the number of items per page
 * @param totalRecords the total number of records available
 */
public record PaginationInfo(int pageNumber, int pageSize, long totalRecords) {

    /** The total number of pages available. */
    public int totalPages() {
        return (int) Math.ceil((double) totalRecords / pageSize);
    }

    /** Indicates whether there is a next page available. */
    public boolean hasNextPage() {
        return pageNumber < totalPages();
    }

    /** Indicates whether there is a previous page available. */
    public boolean hasPreviousPage() {
        return pageNumber > 1;
    }
}
