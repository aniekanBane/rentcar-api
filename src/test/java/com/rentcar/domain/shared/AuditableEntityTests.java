package com.rentcar.domain.shared;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

/** Unit test suite for the {@link AuditableEntity}. */
class AuditableEntityTests {

    @Test
    void auditFieldsShouldBeNullWhenEntityIsNew() {
        // Arrange
        var entity = new TestAuditableEntity();

        // Assert
        assertThat(entity.getVersion()).isNull();
        assertThat(entity.getCreatedAt()).isNull();
        assertThat(entity.getLastModifiedAt()).isNull();
        assertThat(entity.isTransient()).isTrue();
    }

    @Test
    void getVersionShouldReturnAssignedVersion() {
        // Arrange
        var entity = new TestAuditableEntity();
        ReflectionTestUtils.setField(entity, "version", 1L);

        // Act
        Long result = entity.getVersion();

        // Assert
        assertThat(result).isEqualTo(1L);
    }

    @Test
    void getCreatedAtShouldReturnAssignedTimestamp() {
        // Arrange
        var entity = new TestAuditableEntity();
        Instant createdAt = Instant.parse("2026-12-09T01:00:00Z");
        ReflectionTestUtils.setField(entity, "createdAt", createdAt);

        // Act
        Instant result = entity.getCreatedAt();

        // Assert
        assertThat(result).isEqualTo(createdAt);
    }

    @Test
    void getLastModifiedAtShouldReturnAssignedTimestamp() {
        // Arrange
        var entity = new TestAuditableEntity();
        Instant lastModifiedAt = Instant.parse("2026-12-09T02:00:00Z");
        ReflectionTestUtils.setField(entity, "lastModifiedAt", lastModifiedAt);

        // Act
        Instant result = entity.getLastModifiedAt();

        // Assert
        assertThat(result).isEqualTo(lastModifiedAt);
    }

    private static class TestAuditableEntity extends AuditableEntity {
        // No additional fields or methods needed for this test
    }
}
