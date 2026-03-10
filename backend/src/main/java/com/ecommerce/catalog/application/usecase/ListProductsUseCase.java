package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.query.ProductFilter;
import com.ecommerce.catalog.domain.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListProductsUseCase {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<Product> execute(ProductFilter filter, boolean includeInactive) {
        return productRepository.findAll(filter, includeInactive);
    }
}
