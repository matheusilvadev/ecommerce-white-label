package com.ecommerce.catalog.infrastructure.jpa;

import com.ecommerce.catalog.domain.Money;
import com.ecommerce.catalog.domain.Product;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class ProductJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, unique = true, length = 250)
    private String slug;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "price_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal priceAmount;

    @Column(name = "price_currency", nullable = false, length = 3)
    private String priceCurrency;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    static ProductJpaEntity fromDomain(Product product) {
        var entity         = new ProductJpaEntity();
        entity.id            = product.getId();
        entity.name          = product.getName();
        entity.slug          = product.getSlug();
        entity.description   = product.getDescription();
        entity.priceAmount   = product.getPrice().getAmount();
        entity.priceCurrency = product.getPrice().getCurrency();
        entity.categoryId    = product.getCategoryId();
        entity.stockQuantity = product.getStockQuantity();
        entity.active        = product.isActive();
        entity.createdAt     = product.getCreatedAt();
        entity.updatedAt     = product.getUpdatedAt();
        return entity;
    }

    Product toDomain() {
        return Product.reconstitute(id, name, slug, description,
            Money.of(priceAmount, priceCurrency), categoryId,
            stockQuantity, active, createdAt, updatedAt);
    }
}
