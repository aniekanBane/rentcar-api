package com.rentcar.features.shared;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.rentcar.features.shared.models.PageCriteria;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test suite for the {@link PageCriteria} record. */
class PageCriteriaTests {

    @Test
    void noArgsConstructorShouldUseDefaults() {
        // Act
        var criteria = new PageCriteria();

        // Assert
        assertThat(criteria.pageIndex()).isEqualTo(PageCriteria.MIN_PAGE_INDEX);
        assertThat(criteria.pageSize()).isEqualTo(PageCriteria.DEFAULT_PAGE_SIZE);
    }

    @ParameterizedTest
    @ValueSource(ints = {-10, 0})
    void constructorShouldClampPageIndexBelowMinimumToMinPageIndex(int rawPageIndex) {
        // Act
        var criteria = new PageCriteria(rawPageIndex, 10);

        // Assert
        assertThat(criteria.pageIndex()).isEqualTo(PageCriteria.MIN_PAGE_INDEX);
    }

    @ParameterizedTest
    @ValueSource(ints = {-5, 0, 4})
    void constructorShouldClampPageSizeBelowMinimumToMinPageSize(int rawPageSize) {
        // Act
        var criteria = new PageCriteria(1, rawPageSize);

        // Assert
        assertThat(criteria.pageSize()).isEqualTo(PageCriteria.MIN_PAGE_SIZE);
    }

    @ParameterizedTest
    @ValueSource(ints = {51, 100})
    void constructorShouldClampPageSizeAboveMaximumToMaxPageSize(int rawPageSize) {
        // Act
        var criteria = new PageCriteria(1, rawPageSize);

        // Assert
        assertThat(criteria.pageSize()).isEqualTo(PageCriteria.MAX_PAGE_SIZE);
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10, 25, 50})
    void constructorShouldPreserveValidPageIndexAndPageSize(int validPageSize) {
        // Act
        var criteria = new PageCriteria(3, validPageSize);

        // Assert
        assertThat(criteria.pageIndex()).isEqualTo(3);
        assertThat(criteria.pageSize()).isEqualTo(validPageSize);
    }

    @Test
    void toPageableShouldConvertToZeroBasedPageNumberWithSort() {
        // Arrange
        var criteria = new PageCriteria(3, 20);
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");

        // Act
        Pageable pageable = criteria.toPageable(sort);

        // Assert
        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(20);
        assertThat(pageable.getSort()).isEqualTo(sort);
    }
}
