package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.command.CreateCategoryCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.domain.SlugUtils;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateCategoryUseCase {

    private final CategoryRepository categoryRepository;

    @Transactional
    public Category execute(CreateCategoryCommand command) {
        String slug = SlugUtils.generate(command.name());
        if (categoryRepository.existsBySlug(slug)) {
            throw new BusinessException("SLUG_ALREADY_EXISTS",
                "Já existe uma categoria com esse slug: " + slug, HttpStatus.CONFLICT);
        }
        return categoryRepository.save(Category.create(command.name()));
    }
}
