package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.usecase.ListCategoriesUseCase;
import com.ecommerce.catalog.domain.Category;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListCategoriesUseCaseTest {

    @Mock CategoryRepository categoryRepository;
    @InjectMocks ListCategoriesUseCase listCategoriesUseCase;

    @Test
    void shouldReturnOnlyActiveCategoriesByDefault() {
        Category active = Category.create("Eletrônicos");
        when(categoryRepository.findAllActive()).thenReturn(List.of(active));

        List<Category> result = listCategoriesUseCase.execute(false);

        assertThat(result).hasSize(1);
        verify(categoryRepository).findAllActive();
        verify(categoryRepository, never()).findAll();
    }

    @Test
    void shouldReturnAllCategoriesWhenIncludeInactiveTrue() {
        Category active = Category.create("Eletrônicos");
        Category inactive = Category.create("Obsoletos");
        inactive.deactivate();
        when(categoryRepository.findAll()).thenReturn(List.of(active, inactive));

        List<Category> result = listCategoriesUseCase.execute(true);

        assertThat(result).hasSize(2);
        verify(categoryRepository).findAll();
        verify(categoryRepository, never()).findAllActive();
    }

    @Test
    void shouldReturnEmptyListWhenNoActiveCategories() {
        when(categoryRepository.findAllActive()).thenReturn(List.of());

        List<Category> result = listCategoriesUseCase.execute(false);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenNoCategories() {
        when(categoryRepository.findAll()).thenReturn(List.of());

        List<Category> result = listCategoriesUseCase.execute(true);

        assertThat(result).isEmpty();
    }
}
