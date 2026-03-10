package com.ecommerce.catalog.interface_.dto.response;

import com.ecommerce.catalog.domain.Product;

import java.time.Instant;
import java.util.UUID;

public record ProductResponse(
    UUID          id,
    String        name,
    String        slug,
    String        description,
    MoneyResponse price,
    UUID          categoryId,
    int           stockQuantity,
    boolean       active,
    Instant       createdAt,
    Instant       updatedAt
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getSlug(),
            product.getDescription(),
            MoneyResponse.from(product.getPrice()),
            product.getCategoryId(),
            product.getStockQuantity(),
            product.isActive(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
}
