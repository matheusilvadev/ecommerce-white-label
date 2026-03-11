package com.ecommerce.cart.application;

import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.application.usecase.RemoveItemFromCartUseCase;
import com.ecommerce.cart.domain.Cart;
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
class RemoveItemFromCartUseCaseTest {

    @Mock CartRepository cartRepository;
    @InjectMocks RemoveItemFromCartUseCase removeItemFromCartUseCase;

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    @Test
    void shouldRemoveItemFromCart() {
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 2);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = removeItemFromCartUseCase.execute(USER_ID, PRODUCT_ID);

        assertThat(result.getItems()).isEmpty();
        verify(cartRepository).save(any());
    }

    @Test
    void shouldBeNoOpWhenCartDoesNotExist() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatCode(() -> removeItemFromCartUseCase.execute(USER_ID, PRODUCT_ID))
            .doesNotThrowAnyException();

        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldBeNoOpWhenItemNotInCart() {
        Cart cart = Cart.empty(USER_ID);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = removeItemFromCartUseCase.execute(USER_ID, PRODUCT_ID);

        assertThat(result.getItems()).isEmpty();
    }

    @Test
    void shouldNotRemoveOtherItemsWhenRemovingOne() {
        UUID product2 = UUID.randomUUID();
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 1)
            .addItem(product2, "Mouse", new BigDecimal("49.90"), 1);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = removeItemFromCartUseCase.execute(USER_ID, PRODUCT_ID);

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).productId()).isEqualTo(product2);
    }
}
