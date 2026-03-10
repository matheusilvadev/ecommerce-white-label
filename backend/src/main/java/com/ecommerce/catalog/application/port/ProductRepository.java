package com.ecommerce.catalog.application.port;

import com.ecommerce.catalog.application.query.ProductFilter;
import com.ecommerce.catalog.domain.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {

    Product          save(Product product);
    Optional<Product> findById(UUID id);
    boolean          existsBySlug(String slug);
    boolean          existsByCategoryId(UUID categoryId);
    List<Product>    findAll(ProductFilter filter, boolean includeInactive);
    void             deleteById(UUID id);
}
