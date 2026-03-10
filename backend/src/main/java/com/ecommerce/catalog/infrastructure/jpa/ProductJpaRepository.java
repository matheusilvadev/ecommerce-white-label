package com.ecommerce.catalog.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

interface ProductJpaRepository
    extends JpaRepository<ProductJpaEntity, UUID>,
            JpaSpecificationExecutor<ProductJpaEntity> {

    boolean existsBySlug(String slug);
    boolean existsByCategoryId(UUID categoryId);
}
