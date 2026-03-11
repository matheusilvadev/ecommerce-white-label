package com.ecommerce.cart.application;

import com.ecommerce.cart.application.command.UpdateItemCommand;
import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.application.usecase.UpdateItemQuantityUseCase;
import com.ecommerce.cart.domain.Cart;
import com.ecommerce.shared.exception.BusinessException;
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
class UpdateItemQuantityUseCaseTest {

    @Mock CartRepository cartRepository;
    @InjectMocks UpdateItemQuantityUseCase updateItemQuantityUseCase;

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    private Cart cartWithProduct() {
        return Cart.empty(USER_ID).addItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 2);
    }

    @Test
    void shouldUpdateItemQuantity() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cartWithProduct()));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = updateItemQuantityUseCase.execute(new UpdateItemCommand(USER_ID, PRODUCT_ID, 5));

        assertThat(result.getItems().get(0).quantity()).isEqualTo(5);
        verify(cartRepository).save(any());
    }

    @Test
    void shouldRemoveItemWhenQuantityIsZero() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(cartWithProduct()));
        when(cartRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Cart result = updateItemQuantityUseCase.execute(new UpdateItemCommand(USER_ID, PRODUCT_ID, 0));

        assertThat(result.getItems()).isEmpty();
    }

    @Test
    void shouldThrowWhenQuantityIsNegative() {
        assertThatThrownBy(() ->
            updateItemQuantityUseCase.execute(new UpdateItemCommand(USER_ID, PRODUCT_ID, -1)))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(cartRepository);
    }

    @Test
    void shouldThrowWhenCartDoesNotExist() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
            updateItemQuantityUseCase.execute(new UpdateItemCommand(USER_ID, PRODUCT_ID, 3)))
            .isInstanceOf(NotFoundException.class);

        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenItemNotInCart() {
        when(cartRepository.findByUserId(USER_ID)).thenReturn(Optional.of(Cart.empty(USER_ID)));

        assertThatThrownBy(() ->
            updateItemQuantityUseCase.execute(new UpdateItemCommand(USER_ID, PRODUCT_ID, 3)))
            .isInstanceOf(NotFoundException.class);

        verify(cartRepository, never()).save(any());
    }
}
