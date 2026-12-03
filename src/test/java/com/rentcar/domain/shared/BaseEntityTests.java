package com.rentcar.domain.shared;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test suite for the {@link BaseEntity}. */
class BaseEntityTests {

    @Test
    void getIdShouldReturnNullWhenEntityIsNew() {
        // Arrange
        var entity = new TestEntity();

        // Act
        UUID id = entity.getId();

        // Assert
        assertThat(id).isNull();
    }

    @Test
    void isTransientShouldReturnTrueWhenIdIsNull() {
        // Arrange
        var entity = new TestEntity();

        // Act
        boolean isTransient = entity.isTransient();

        // Assert
        assertThat(isTransient).isTrue();
    }

    @Test
    void isTransientShouldReturnFalseWhenIdIsSet() {
        // Arrange
        var entity = new TestEntity();
        ReflectionTestUtils.setField(entity, "id", UUID.randomUUID());

        // Act
        boolean isTransient = entity.isTransient();

        // Assert
        assertThat(isTransient).isFalse();
    }

    @Test
    void toStringShouldReturnClassNameAndId() {
        // Arrange
        var entity = new TestEntity();

        // Act
        String result = entity.toString();

        // Assert
        assertThat(result).isEqualTo("TestEntity [id='null']");
    }

    @Test
    void toStringShouldReturnClassNameAndAssignedIdWhenIdIsSet() {
        // Arrange
        var entity = new TestEntity();
        UUID id = UUID.fromString("01938a4b-0000-7000-8000-000000000001");
        ReflectionTestUtils.setField(entity, "id", id);

        // Act
        String result = entity.toString();

        // Assert
        assertThat(result).isEqualTo("TestEntity [id='01938a4b-0000-7000-8000-000000000001']");
    }

    private static class TestEntity extends BaseEntity {
        // No additional fields or methods needed for this test
    }
}
