package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.command.CreateProductCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.catalog.domain.SlugUtils;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateProductUseCase {

    private final CategoryRepository categoryRepository;
    private final ProductRepository  productRepository;

    @Transactional
    public Product execute(CreateProductCommand command) {
        categoryRepository.findById(command.categoryId())
            .orElseThrow(() -> new NotFoundException(
                "Categoria não encontrada: " + command.categoryId()));

        String slug = SlugUtils.generate(command.name());
        if (productRepository.existsBySlug(slug)) {
            throw new BusinessException("SLUG_ALREADY_EXISTS",
                "Já existe um produto com esse slug: " + slug, HttpStatus.CONFLICT);
        }

        return productRepository.save(
            Product.create(command.name(), command.description(),
                command.price(), command.categoryId()));
    }
}
