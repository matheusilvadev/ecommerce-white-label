package com.ecommerce.catalog.application.usecase;

import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.domain.Category;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ListCategoriesUseCase {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<Category> execute(boolean includeInactive) {
        return includeInactive
            ? categoryRepository.findAll()
            : categoryRepository.findAllActive();
    }
}
