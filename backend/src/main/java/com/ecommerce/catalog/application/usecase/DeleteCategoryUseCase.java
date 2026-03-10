package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DeleteCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final ProductRepository  productRepository;

    @Transactional
    public void execute(UUID id) {
        categoryRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Categoria não encontrada: " + id));

        if (productRepository.existsByCategoryId(id)) {
            throw new BusinessException("CATEGORY_HAS_PRODUCTS",
                "Não é possível remover uma categoria que possui produtos vinculados");
        }

        categoryRepository.deleteById(id);
    }
}
