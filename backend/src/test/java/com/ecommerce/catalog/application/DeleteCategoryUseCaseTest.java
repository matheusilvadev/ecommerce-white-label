package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.usecase.DeleteCategoryUseCase;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteCategoryUseCaseTest {

    @Mock CategoryRepository categoryRepository;
    @Mock ProductRepository productRepository;
    @InjectMocks DeleteCategoryUseCase deleteCategoryUseCase;

    @Test
    void shouldDeleteCategorySuccessfully() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsByCategoryId(id)).thenReturn(false);

        deleteCategoryUseCase.execute(id);

        verify(categoryRepository).deleteById(id);
    }

    @Test
    void shouldThrowWhenCategoryDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deleteCategoryUseCase.execute(id))
            .isInstanceOf(NotFoundException.class);

        verify(categoryRepository, never()).deleteById(any());
    }

    @Test
    void shouldThrowWhenCategoryHasProducts() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsByCategoryId(id)).thenReturn(true);

        assertThatThrownBy(() -> deleteCategoryUseCase.execute(id))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("produto");
    }

    @Test
    void shouldNotDeleteWhenCategoryHasProducts() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsByCategoryId(id)).thenReturn(true);

        assertThatThrownBy(() -> deleteCategoryUseCase.execute(id));

        verify(categoryRepository, never()).deleteById(any());
    }

    @Test
    void shouldCheckForProductsBeforeDeleting() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsByCategoryId(id)).thenReturn(false);

        deleteCategoryUseCase.execute(id);

        var inOrder = inOrder(productRepository, categoryRepository);
        inOrder.verify(productRepository).existsByCategoryId(id);
        inOrder.verify(categoryRepository).deleteById(id);
    }
}
