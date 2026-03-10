package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.command.UpdateProductStockCommand;
import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.usecase.UpdateProductStockUseCase;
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
class UpdateProductStockUseCaseTest {

    @Mock ProductRepository productRepository;
    @InjectMocks UpdateProductStockUseCase updateProductStockUseCase;

    private static final Money PRICE = Money.of(new BigDecimal("99.90"), "BRL");

    private Product productWithStock(int initialStock) {
        Product p = Product.create("Notebook", "Desc", PRICE, UUID.randomUUID());
        if (initialStock > 0) p.addStock(initialStock);
        return p;
    }

    @Test
    void shouldAddStockWhenDeltaIsPositive() {
        UUID productId = UUID.randomUUID();
        Product product = productWithStock(5);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Product result = updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, 10));

        assertThat(result.getStockQuantity()).isEqualTo(15);
    }

    @Test
    void shouldRemoveStockWhenDeltaIsNegative() {
        UUID productId = UUID.randomUUID();
        Product product = productWithStock(10);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Product result = updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, -4));

        assertThat(result.getStockQuantity()).isEqualTo(6);
    }

    @Test
    void shouldPersistStockChange() {
        UUID productId = UUID.randomUUID();
        Product product = productWithStock(5);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, 10));

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldThrowWhenProductDoesNotExist() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, 5)))
            .isInstanceOf(NotFoundException.class);

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenRemovingMoreThanAvailable() {
        UUID productId = UUID.randomUUID();
        Product product = productWithStock(5);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, -10)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("estoque");

        verify(productRepository, never()).save(any());
    }

    @Test
    void shouldNotPersistWhenRemovalExceedsStock() {
        UUID productId = UUID.randomUUID();
        Product product = productWithStock(5);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, -10)));

        verify(productRepository, never()).save(any());
    }
}
