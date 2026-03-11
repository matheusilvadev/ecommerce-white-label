package com.ecommerce.cart.application;

import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.application.usecase.ClearCartUseCase;
import com.ecommerce.cart.domain.Cart;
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
class ClearCartUseCaseTest {

    @Mock CartRepository cartRepository;
    @InjectMocks ClearCartUseCase clearCartUseCase;

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    @Test
    void shouldClearAllItemsFromCart() {
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 2);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        clearCartUseCase.execute(USER_ID);

        var captor = ArgumentCaptor.forClass(Cart.class);
        verify(cartRepository).save(captor.capture());
        assertThat(captor.getValue().isEmpty()).isTrue();
    }

    @Test
    void shouldBeIdempotentWhenCartDoesNotExist() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatCode(() -> clearCartUseCase.execute(USER_ID)).doesNotThrowAnyException();

        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldBeIdempotentWhenCartIsAlreadyEmpty() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(Cart.empty(USER_ID)));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        clearCartUseCase.execute(USER_ID);

        verify(cartRepository).save(any());
    }
}
