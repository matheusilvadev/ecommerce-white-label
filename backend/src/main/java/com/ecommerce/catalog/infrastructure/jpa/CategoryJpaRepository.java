package com.ecommerce.catalog.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

interface CategoryJpaRepository extends JpaRepository<CategoryJpaEntity, UUID> {

    boolean existsBySlug(String slug);
    List<CategoryJpaEntity> findAllByActiveTrue();
}
