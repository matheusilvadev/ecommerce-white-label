package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.command.UpdateCategoryCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.domain.SlugUtils;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateCategoryUseCase {

    private final CategoryRepository categoryRepository;

    @Transactional
    public Category execute(UpdateCategoryCommand command) {
        Category category = categoryRepository.findById(command.id())
            .orElseThrow(() -> new NotFoundException("Categoria não encontrada: " + command.id()));

        String newSlug = SlugUtils.generate(command.name());
        if (!newSlug.equals(category.getSlug()) && categoryRepository.existsBySlug(newSlug)) {
            throw new BusinessException("SLUG_ALREADY_EXISTS",
                "Já existe uma categoria com esse slug: " + newSlug, HttpStatus.CONFLICT);
        }

        category.rename(command.name());
        return categoryRepository.save(category);
    }
}
