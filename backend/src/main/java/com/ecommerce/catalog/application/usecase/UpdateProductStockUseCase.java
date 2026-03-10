package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.command.UpdateProductStockCommand;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateProductStockUseCase {

    private final ProductRepository productRepository;

    @Transactional
    public Product execute(UpdateProductStockCommand command) {
        Product product = productRepository.findById(command.productId())
            .orElseThrow(() -> new NotFoundException(
                "Produto não encontrado: " + command.productId()));

        if (command.delta() > 0) {
            product.addStock(command.delta());
        } else if (command.delta() < 0) {
            product.removeStock(-command.delta());
        }

        return productRepository.save(product);
    }
}
