package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.command.UpdateProductCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateProductUseCase {

    private final ProductRepository  productRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public Product execute(UpdateProductCommand command) {
        Product product = productRepository.findById(command.id())
            .orElseThrow(() -> new NotFoundException("Produto não encontrado: " + command.id()));

        categoryRepository.findById(command.categoryId())
            .orElseThrow(() -> new NotFoundException(
                "Categoria não encontrada: " + command.categoryId()));

        product.update(command.name(), command.description(),
            command.price(), command.categoryId());
        return productRepository.save(product);
    }
}
