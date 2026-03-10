package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.query.ProductFilter;
import com.ecommerce.catalog.application.usecase.ListProductsUseCase;
import com.ecommerce.catalog.domain.Money;
import com.ecommerce.catalog.domain.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListProductsUseCaseTest {

    @Mock ProductRepository productRepository;
    @InjectMocks ListProductsUseCase listProductsUseCase;

    private static final Money PRICE = Money.of(new BigDecimal("99.90"), "BRL");

    private Product activeProduct(String name) {
        Product p = Product.create(name, "Desc", PRICE, UUID.randomUUID());
        p.activate();
        return p;
    }

    @Test
    void shouldReturnActiveProductsByDefault() {
        Product active = activeProduct("Notebook");
        when(productRepository.findAll(any(ProductFilter.class), eq(false))).thenReturn(List.of(active));

        List<Product> result = listProductsUseCase.execute(ProductFilter.empty(), false);

        assertThat(result).hasSize(1);
        verify(productRepository).findAll(any(ProductFilter.class), eq(false));
    }

    @Test
    void shouldReturnAllProductsWhenIncludeInactiveTrue() {
        Product active   = activeProduct("Notebook");
        Product inactive = Product.create("Teclado", "Desc", PRICE, UUID.randomUUID());
        when(productRepository.findAll(any(ProductFilter.class), eq(true))).thenReturn(List.of(active, inactive));

        List<Product> result = listProductsUseCase.execute(ProductFilter.empty(), true);

        assertThat(result).hasSize(2);
        verify(productRepository).findAll(any(ProductFilter.class), eq(true));
    }

    @Test
    void shouldPassFilterToRepository() {
        UUID categoryId   = UUID.randomUUID();
        ProductFilter filter = new ProductFilter(categoryId, "notebook", null, null);
        when(productRepository.findAll(eq(filter), eq(false))).thenReturn(List.of());

        listProductsUseCase.execute(filter, false);

        verify(productRepository).findAll(filter, false);
    }

    @Test
    void shouldReturnEmptyListWhenNoProductsMatch() {
        when(productRepository.findAll(any(ProductFilter.class), eq(false))).thenReturn(List.of());

        List<Product> result = listProductsUseCase.execute(ProductFilter.empty(), false);

        assertThat(result).isEmpty();
    }

    @Test
    void shouldSupportPriceRangeFilter() {
        ProductFilter filter = new ProductFilter(null, null,
            new BigDecimal("50.00"), new BigDecimal("200.00"));
        when(productRepository.findAll(eq(filter), eq(false))).thenReturn(List.of());

        listProductsUseCase.execute(filter, false);

        verify(productRepository).findAll(filter, false);
    }
}
