package com.ecommerce.catalog.application.query;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductFilter(
    UUID       categoryId,
    String     search,
    BigDecimal minPrice,
    BigDecimal maxPrice
) {
    public static ProductFilter empty() {
        return new ProductFilter(null, null, null, null);
    }
}
