package com.ecommerce.catalog.infrastructure.jpa;

import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.query.ProductFilter;
import com.ecommerce.catalog.domain.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository jpaRepository;

    @Override
    public Product save(Product product) {
        return jpaRepository.save(ProductJpaEntity.fromDomain(product)).toDomain();
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return jpaRepository.findById(id).map(ProductJpaEntity::toDomain);
    }

    @Override
    public boolean existsBySlug(String slug) {
        return jpaRepository.existsBySlug(slug);
    }

    @Override
    public boolean existsByCategoryId(UUID categoryId) {
        return jpaRepository.existsByCategoryId(categoryId);
    }

    @Override
    public List<Product> findAll(ProductFilter filter, boolean includeInactive) {
        Specification<ProductJpaEntity> spec = buildSpec(filter, includeInactive);
        return jpaRepository.findAll(spec).stream()
            .map(ProductJpaEntity::toDomain)
            .toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    // ── spec builder ──────────────────────────────────────────────────────────

    private Specification<ProductJpaEntity> buildSpec(ProductFilter filter, boolean includeInactive) {
        Specification<ProductJpaEntity> spec = Specification.where(null);

        if (!includeInactive) {
            spec = spec.and((root, q, cb) -> cb.isTrue(root.get("active")));
        }
        if (filter.categoryId() != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("categoryId"), filter.categoryId()));
        }
        if (filter.search() != null && !filter.search().isBlank()) {
            String pattern = "%" + filter.search().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("name")), pattern));
        }
        if (filter.minPrice() != null) {
            spec = spec.and((root, q, cb) ->
                cb.greaterThanOrEqualTo(root.get("priceAmount"), filter.minPrice()));
        }
        if (filter.maxPrice() != null) {
            spec = spec.and((root, q, cb) ->
                cb.lessThanOrEqualTo(root.get("priceAmount"), filter.maxPrice()));
        }

        return spec;
    }
}
