package com.rentcar.features.shared;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.rentcar.features.shared.api.PagedResponse;
import com.rentcar.features.shared.api.PaginationInfo;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test suite for {@link PagedResponse} and {@link PaginationInfo}. */
class PagedResponseTests {

    @Nested
    class OfFactoryTests {

        @Test
        void ofShouldConvertPageToPagedResponseWithOneBasedPageNumber() {
            // Arrange
            Page<String> page = new PageImpl<>(List.of("a", "b"), PageRequest.of(1, 10), 25);

            // Act
            PagedResponse<String> response = PagedResponse.of(page);

            // Assert
            assertThat(response.items()).containsExactly("a", "b");
            assertThat(response.pagination()).isEqualTo(new PaginationInfo(2, 10, 25));
        }

        @Test
        void ofShouldHandleEmptyPage() {
            // Arrange
            Page<String> emptyPage = Page.empty(PageRequest.of(0, 10));

            // Act
            PagedResponse<String> response = PagedResponse.of(emptyPage);

            // Assert
            assertThat(response.items()).isEmpty();
            assertThat(response.pagination()).isEqualTo(new PaginationInfo(1, 10, 0));
        }

        @Test
        void ofWithMapperShouldTransformItemsAndPreservePaginationInfo() {
            // Arrange
            Page<Integer> page = new PageImpl<>(List.of(1, 2, 3), PageRequest.of(0, 5), 12);

            // Act
            PagedResponse<String> response = PagedResponse.of(page, n -> "item-" + n);

            // Assert
            assertThat(response.items()).containsExactly("item-1", "item-2", "item-3");
            assertThat(response.pagination()).isEqualTo(new PaginationInfo(1, 5, 12));
        }
    }

    @Nested
    class PaginationInfoTests {

        @ParameterizedTest
        @CsvSource({"0, 10, 0", "3, 10, 1", "20, 10, 2", "21, 10, 3"})
        void totalPagesShouldRoundUpTotalRecordsDividedByPageSize(long totalRecords, int pageSize, int expectedPages) {
            // Arrange
            var info = new PaginationInfo(1, pageSize, totalRecords);

            // Assert
            assertThat(info.totalPages()).isEqualTo(expectedPages);
        }

        @Test
        void hasNextPageShouldReturnTrueWhenBeforeLastPage() {
            var info = new PaginationInfo(1, 10, 25);
            assertThat(info.hasNextPage()).isTrue();
        }

        @Test
        void hasNextPageShouldReturnFalseWhenOnLastPageOrEmpty() {
            assertThat(new PaginationInfo(3, 10, 25).hasNextPage()).isFalse();
            assertThat(new PaginationInfo(1, 10, 0).hasNextPage()).isFalse();
        }

        @Test
        void hasPreviousPageShouldReturnFalseOnFirstPageAndTrueAfterFirstPage() {
            assertThat(new PaginationInfo(1, 10, 25).hasPreviousPage()).isFalse();
            assertThat(new PaginationInfo(2, 10, 25).hasPreviousPage()).isTrue();
        }
    }
}
