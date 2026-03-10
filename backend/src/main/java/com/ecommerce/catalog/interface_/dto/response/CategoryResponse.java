package com.ecommerce.catalog.interface_.dto.response;

import com.ecommerce.catalog.domain.Category;

import java.time.Instant;
import java.util.UUID;

public record CategoryResponse(
    UUID    id,
    String  name,
    String  slug,
    boolean active,
    Instant createdAt,
    Instant updatedAt
) {
    public static CategoryResponse from(Category category) {
        return new CategoryResponse(
            category.getId(),
            category.getName(),
            category.getSlug(),
            category.isActive(),
            category.getCreatedAt(),
            category.getUpdatedAt()
        );
    }
}
