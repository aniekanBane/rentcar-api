package com.rentcar.domain.shared;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Base mapped superclass for entities which can be tracked. */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class AuditableEntity extends BaseEntity {

    @Version
    private Long version;

    @Column(nullable = false, updatable = false)
    private @CreatedDate Instant createdAt;

    @Column(nullable = false)
    private @LastModifiedDate Instant lastModifiedAt;
}
