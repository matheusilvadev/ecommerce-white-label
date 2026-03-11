package com.ecommerce.cart.application;

import com.ecommerce.cart.application.command.AddItemCommand;
import com.ecommerce.cart.application.dto.ProductInfo;
import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.application.port.ProductCatalogPort;
import com.ecommerce.cart.application.usecase.AddItemToCartUseCase;
import com.ecommerce.cart.domain.Cart;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddItemToCartUseCaseTest {

    @Mock CartRepository cartRepository;
    @Mock ProductCatalogPort productCatalogPort;
    @InjectMocks AddItemToCartUseCase addItemToCartUseCase;

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final ProductInfo PRODUCT =
        new ProductInfo(PRODUCT_ID, "Notebook", new BigDecimal("99.90"));

    @Test
    void shouldAddItemToNewCart() {
        when(productCatalogPort.findById(PRODUCT_ID)).thenReturn(PRODUCT);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, 2));

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).quantity()).isEqualTo(2);
        assertThat(result.getItems().get(0).unitPrice()).isEqualByComparingTo("99.90");
    }

    @Test
    void shouldIncrementQuantityWhenProductAlreadyInCart() {
        Cart existing = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 1);
        when(productCatalogPort.findById(PRODUCT_ID)).thenReturn(PRODUCT);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(existing));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, 3));

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).quantity()).isEqualTo(4);
    }

    @Test
    void shouldUsePriceFromCatalogNotFromCommand() {
        when(productCatalogPort.findById(PRODUCT_ID)).thenReturn(PRODUCT);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, 1));

        assertThat(result.getItems().get(0).unitPrice()).isEqualByComparingTo("99.90");
        verify(productCatalogPort).findById(PRODUCT_ID);
    }

    @Test
    void shouldThrowWhenProductNotFound() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(productCatalogPort.findById(PRODUCT_ID))
            .thenThrow(new NotFoundException("Produto não encontrado"));

        assertThatThrownBy(() ->
            addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, 1)))
            .isInstanceOf(NotFoundException.class);

        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenQuantityIsZero() {
        assertThatThrownBy(() ->
            addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, 0)))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(productCatalogPort, cartRepository);
    }

    @Test
    void shouldThrowWhenQuantityIsNegative() {
        assertThatThrownBy(() ->
            addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, -1)))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(productCatalogPort, cartRepository);
    }

    @Test
    void shouldSaveCartAfterAddingItem() {
        when(productCatalogPort.findById(PRODUCT_ID)).thenReturn(PRODUCT);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, 2));

        var captor = ArgumentCaptor.forClass(Cart.class);
        verify(cartRepository).save(captor.capture());
        assertThat(captor.getValue().getItems()).hasSize(1);
    }

    @Test
    void shouldSetProductNameFromCatalog() {
        when(productCatalogPort.findById(PRODUCT_ID)).thenReturn(PRODUCT);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = addItemToCartUseCase.execute(new AddItemCommand(USER_ID, PRODUCT_ID, 1));

        assertThat(result.getItems().get(0).productName()).isEqualTo("Notebook");
    }
}
