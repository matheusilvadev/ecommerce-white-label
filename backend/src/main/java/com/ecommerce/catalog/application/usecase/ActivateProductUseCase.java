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
public class ActivateProductUseCase {

    private final ProductRepository productRepository;

    @Transactional
    public Product execute(UUID productId) {
        Product product = productRepository.findById(productId)
            .orElseThrow(() -> new NotFoundException("Produto não encontrado: " + productId));
        product.activate();
        return productRepository.save(product);
    }
}
