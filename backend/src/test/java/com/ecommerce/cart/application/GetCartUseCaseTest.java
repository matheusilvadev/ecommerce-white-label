package com.ecommerce.cart.application;

import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.application.usecase.GetCartUseCase;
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
class GetCartUseCaseTest {

    @Mock CartRepository cartRepository;
    @InjectMocks GetCartUseCase getCartUseCase;

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    @Test
    void shouldReturnCartWhenExists() {
        Cart cart = Cart.empty(USER_ID).addItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 2);
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cart));

        Cart result = getCartUseCase.execute(USER_ID);

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getUserId()).isEqualTo(USER_ID);
    }

    @Test
    void shouldReturnEmptyCartWhenNotExists() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        Cart result = getCartUseCase.execute(USER_ID);

        assertThat(result.isEmpty()).isTrue();
        assertThat(result.getUserId()).isEqualTo(USER_ID);
    }

    @Test
    void shouldNeverThrowForAnyUserId() {
        when(cartRepository.findByUserId(any())).thenReturn(Optional.empty());

        assertThatCode(() -> getCartUseCase.execute(UUID.randomUUID()))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldNeverPersistOnGet() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        getCartUseCase.execute(USER_ID);

        verify(cartRepository, never()).save(any());
    }
}
