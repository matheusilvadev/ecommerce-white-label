package com.ecommerce.catalog.infrastructure.jpa;

import com.ecommerce.catalog.domain.Category;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class CategoryJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String slug;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    static CategoryJpaEntity fromDomain(Category category) {
        var entity      = new CategoryJpaEntity();
        entity.id        = category.getId();
        entity.name      = category.getName();
        entity.slug      = category.getSlug();
        entity.active    = category.isActive();
        entity.createdAt = category.getCreatedAt();
        entity.updatedAt = category.getUpdatedAt();
        return entity;
    }

    Category toDomain() {
        return Category.reconstitute(id, name, slug, active, createdAt, updatedAt);
    }
}
