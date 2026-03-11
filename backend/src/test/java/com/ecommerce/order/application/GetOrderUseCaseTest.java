package com.ecommerce.order.application;

import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.application.usecase.GetOrderUseCase;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.ShippingAddress;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetOrderUseCaseTest {

    @Mock OrderRepository orderRepository;
    @InjectMocks GetOrderUseCase getOrderUseCase;

    private static final UUID USER_ID = UUID.randomUUID();

    private Order anyOrder(UUID userId) {
        return Order.place(userId,
            List.of(new OrderItem(UUID.randomUUID(), "Notebook", new BigDecimal("99.90"), 1)),
            new ShippingAddress("Rua A", "1", null, "SP", "SP", "01310-100", "BR"));
    }

    @Test
    void shouldReturnOrderWhenUserIdMatches() {
        Order order = anyOrder(USER_ID);
        when(orderRepository.findByIdAndUserId(order.getId(), USER_ID))
            .thenReturn(Optional.of(order));

        Order result = getOrderUseCase.execute(order.getId(), USER_ID);

        assertThat(result.getId()).isEqualTo(order.getId());
    }

    @Test
    void shouldThrowNotFoundWhenOrderDoesNotExist() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findByIdAndUserId(orderId, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getOrderUseCase.execute(orderId, USER_ID))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldThrowNotFoundWhenUserIdDoesNotMatch() {
        UUID wrongUserId = UUID.randomUUID();
        Order order = anyOrder(USER_ID);
        when(orderRepository.findByIdAndUserId(order.getId(), wrongUserId))
            .thenReturn(Optional.empty());

        // Não vaza que o pedido existe para outro usuário
        assertThatThrownBy(() -> getOrderUseCase.execute(order.getId(), wrongUserId))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldAlwaysFilterByUserId() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findByIdAndUserId(any(), any())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getOrderUseCase.execute(orderId, USER_ID));

        verify(orderRepository).findByIdAndUserId(orderId, USER_ID);
        verify(orderRepository, never()).findById(any());
    }
}
