package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.port.ProductRepository;
import com.ecommerce.catalog.application.usecase.GetProductUseCase;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetProductUseCaseTest {

    @Mock ProductRepository productRepository;
    @InjectMocks GetProductUseCase getProductUseCase;

    private static final Money PRICE = Money.of(new BigDecimal("99.90"), "BRL");

    @Test
    void shouldReturnActiveProductForPublicAccess() {
        UUID productId = UUID.randomUUID();
        Product product = Product.create("Notebook", "Desc", PRICE, UUID.randomUUID());
        product.activate();
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Product result = getProductUseCase.execute(productId, false);

        assertThat(result.getName()).isEqualTo("Notebook");
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void shouldReturnInactiveProductForAdmin() {
        UUID productId = UUID.randomUUID();
        Product product = Product.create("Notebook", "Desc", PRICE, UUID.randomUUID());
        // produto nasce inativo
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        Product result = getProductUseCase.execute(productId, true);

        assertThat(result.isActive()).isFalse();
    }

    @Test
    void shouldThrowWhenInactiveProductAccessedByNonAdmin() {
        UUID productId = UUID.randomUUID();
        Product product = Product.create("Notebook", "Desc", PRICE, UUID.randomUUID());
        // produto nasce inativo
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> getProductUseCase.execute(productId, false))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowWhenProductDoesNotExist() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getProductUseCase.execute(productId, false))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldQueryByExactProductId() {
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getProductUseCase.execute(productId, false));

        verify(productRepository).findById(productId);
        verifyNoMoreInteractions(productRepository);
    }
}
