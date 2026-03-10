package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.command.CreateProductCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.usecase.CreateProductUseCase;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.domain.Money;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateProductUseCaseTest {

    @Mock CategoryRepository categoryRepository;
    @Mock ProductRepository productRepository;
    @InjectMocks CreateProductUseCase createProductUseCase;

    private static final Money PRICE = Money.of(new BigDecimal("99.90"), "BRL");

    @Test
    void shouldCreateProductSuccessfully() {
        UUID categoryId = UUID.randomUUID();
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsBySlug(anyString())).thenReturn(false);
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Product result = createProductUseCase.execute(
            new CreateProductCommand("Notebook Gamer", "Descrição", PRICE, categoryId));

        assertThat(result.getName()).isEqualTo("Notebook Gamer");
        assertThat(result.getCategoryId()).isEqualTo(categoryId);
        assertThat(result.isActive()).isFalse(); // produto nasce inativo
        assertThat(result.getId()).isNotNull();
    }

    @Test
    void shouldSaveProductToRepository() {
        UUID categoryId = UUID.randomUUID();
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsBySlug(anyString())).thenReturn(false);
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        createProductUseCase.execute(
            new CreateProductCommand("Notebook Gamer", "Desc", PRICE, categoryId));

        var captor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Notebook Gamer");
    }

    @Test
    void shouldThrowWhenCategoryDoesNotExist() {
        UUID categoryId = UUID.randomUUID();
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createProductUseCase.execute(
            new CreateProductCommand("Notebook Gamer", "Desc", PRICE, categoryId)))
            .isInstanceOf(NotFoundException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenSlugAlreadyExists() {
        UUID categoryId = UUID.randomUUID();
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsBySlug("notebook-gamer")).thenReturn(true);

        assertThatThrownBy(() -> createProductUseCase.execute(
            new CreateProductCommand("Notebook Gamer", "Desc", PRICE, categoryId)))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("slug");

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowWithCorrectCodeWhenSlugExists() {
        UUID categoryId = UUID.randomUUID();
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.existsBySlug("notebook-gamer")).thenReturn(true);

        var ex = catchThrowableOfType(
            () -> createProductUseCase.execute(
                new CreateProductCommand("Notebook Gamer", "Desc", PRICE, categoryId)),
            BusinessException.class);

        assertThat(ex.getCode()).isEqualTo("SLUG_ALREADY_EXISTS");
    }

    @Test
    void shouldValidateCategoryBeforeCheckingSlug() {
        UUID categoryId = UUID.randomUUID();
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createProductUseCase.execute(
            new CreateProductCommand("Notebook Gamer", "Desc", PRICE, categoryId)));

        verify(productRepository, never()).existsBySlug(any());
    }
}
