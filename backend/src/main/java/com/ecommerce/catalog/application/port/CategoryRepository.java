package com.ecommerce.catalog.application.port;

import com.ecommerce.catalog.domain.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {

    Category         save(Category category);
    Optional<Category> findById(UUID id);
    List<Category>   findAllActive();
    List<Category>   findAll();
    boolean          existsBySlug(String slug);
    void             deleteById(UUID id);
}
