package com.rentcar.domain.shared;

import java.util.UUID;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

import org.hibernate.annotations.UuidGenerator;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Base mapped superclass for all domain entities.
 *
 * @implNote The identifiers {@code id} is generated using time-ordered UUID version 7
 *     ({@link UuidGenerator.Style#VERSION_7}) via Hibernate's {@link UuidGenerator}.
 */
@MappedSuperclass
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @UuidGenerator(style = UuidGenerator.Style.VERSION_7)
    private @Getter UUID id;

    /**
     * Checks if the entity is transient (null identifier/not yet persisted).
     *
     * @return {@code true} if the entity is transient, {@code false} otherwise
     */
    public boolean isTransient() {
        return id == null;
    }

    /**
     * Returns a concise string representation of this entity including its simple class name and identifier.
     *
     * @implSpec Formats the string as {@code "<SimpleClassName> [id='<id>']"} (for example, {@code "Vehicle
     *     [id='01938a4b-...']"} or {@code "Vehicle [id='null']"}).
     * @return a string representation of this entity
     */
    @Override
    public String toString() {
        String className = this.getClass().getSimpleName();
        return String.format("%s [id='%s']", className, id);
    }
}
