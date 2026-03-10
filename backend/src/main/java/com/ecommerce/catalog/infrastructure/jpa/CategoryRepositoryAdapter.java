package com.ecommerce.catalog.infrastructure.jpa;

import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.domain.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final CategoryJpaRepository jpaRepository;

    @Override
    public Category save(Category category) {
        return jpaRepository.save(CategoryJpaEntity.fromDomain(category)).toDomain();
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return jpaRepository.findById(id).map(CategoryJpaEntity::toDomain);
    }

    @Override
    public List<Category> findAllActive() {
        return jpaRepository.findAllByActiveTrue().stream()
            .map(CategoryJpaEntity::toDomain)
            .toList();
    }

    @Override
    public List<Category> findAll() {
        return jpaRepository.findAll().stream()
            .map(CategoryJpaEntity::toDomain)
            .toList();
    }

    @Override
    public boolean existsBySlug(String slug) {
        return jpaRepository.existsBySlug(slug);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
