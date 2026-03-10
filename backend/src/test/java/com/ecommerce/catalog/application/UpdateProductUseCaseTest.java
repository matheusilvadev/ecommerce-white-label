package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.command.UpdateProductCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.usecase.UpdateProductUseCase;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.catalog.domain.Money;
import com.ecommerce.catalog.domain.Product;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateProductUseCaseTest {

    @Mock ProductRepository productRepository;
    @Mock CategoryRepository categoryRepository;
    @InjectMocks UpdateProductUseCase updateProductUseCase;

    private static final Money PRICE = Money.of(new BigDecimal("99.90"), "BRL");

    private Product buildProduct(UUID categoryId) {
        return Product.create("Notebook", "Desc", PRICE, categoryId);
    }

    @Test
    void shouldUpdateProductSuccessfully() {
        UUID productId  = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        Product product = buildProduct(categoryId);
        Money newPrice  = Money.of(new BigDecimal("149.90"), "BRL");
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Product result = updateProductUseCase.execute(
            new UpdateProductCommand(productId, "Notebook Ultra", "Nova desc", newPrice, categoryId));

        assertThat(result.getName()).isEqualTo("Notebook Ultra");
        assertThat(result.getDescription()).isEqualTo("Nova desc");
        assertThat(result.getPrice()).isEqualTo(newPrice);
    }

    @Test
    void shouldPersistUpdatedProduct() {
        UUID productId  = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        Product product = buildProduct(categoryId);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(Category.create("Eletrônicos")));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        updateProductUseCase.execute(
            new UpdateProductCommand(productId, "Notebook Ultra", "Desc", PRICE, categoryId));

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldThrowWhenProductDoesNotExist() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateProductUseCase.execute(
            new UpdateProductCommand(productId, "Notebook", "Desc", PRICE, UUID.randomUUID())))
            .isInstanceOf(NotFoundException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenNewCategoryDoesNotExist() {
        UUID productId     = UUID.randomUUID();
        UUID oldCategoryId = UUID.randomUUID();
        UUID newCategoryId = UUID.randomUUID();
        Product product = buildProduct(oldCategoryId);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(newCategoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateProductUseCase.execute(
            new UpdateProductCommand(productId, "Notebook", "Desc", PRICE, newCategoryId)))
            .isInstanceOf(NotFoundException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldNotSaveWhenProductNotFound() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateProductUseCase.execute(
            new UpdateProductCommand(productId, "Notebook", "Desc", PRICE, UUID.randomUUID())));

        verify(productRepository, never()).save(any());
        verifyNoInteractions(categoryRepository);
    }
}
