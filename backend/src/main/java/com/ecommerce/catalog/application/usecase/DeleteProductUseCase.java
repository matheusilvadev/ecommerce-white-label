package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeleteProductUseCase {

    private final ProductRepository productRepository;

    @Transactional
    public void execute(UUID productId) {
        productRepository.findById(productId)
            .orElseThrow(() -> new NotFoundException("Produto não encontrado: " + productId));
        productRepository.deleteById(productId);
    }
}
