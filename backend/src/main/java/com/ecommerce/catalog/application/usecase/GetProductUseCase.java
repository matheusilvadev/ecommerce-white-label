package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetProductUseCase {

    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public Product execute(UUID productId, boolean includeInactive) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new NotFoundException("Produto não encontrado: " + productId));

        if (!includeInactive && !product.isActive()) {
            throw new NotFoundException("Produto não encontrado: " + productId);
        }

        return product;
    }
}
