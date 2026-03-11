package com.ecommerce.order.application;

import com.ecommerce.order.application.event.OrderCancelledEvent;
import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.application.port.StockPort;
import com.ecommerce.order.application.usecase.CancelOrderUseCase;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.ShippingAddress;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CancelOrderUseCaseTest {

    @Mock OrderRepository        orderRepository;
    @Mock StockPort              stockPort;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks CancelOrderUseCase cancelOrderUseCase;

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();

    private Order pendingOrder() {
        return Order.place(USER_ID,
            List.of(new OrderItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 2)),
            new ShippingAddress("Rua A", "1", null, "SP", "SP", "01310-100", "BR"));
    }

    @Test
    void shouldCancelPendingOrder() {
        Order order = pendingOrder();
        when(orderRepository.findByIdAndUserId(order.getId(), USER_ID))
            .thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order result = cancelOrderUseCase.execute(order.getId(), USER_ID);

        assertThat(result.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldReleaseStockOnCancel() {
        Order order = pendingOrder();
        when(orderRepository.findByIdAndUserId(order.getId(), USER_ID))
            .thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        cancelOrderUseCase.execute(order.getId(), USER_ID);

        verify(stockPort).releaseStock(PRODUCT_ID, 2);
    }

    @Test
    void shouldPublishOrderCancelledEvent() {
        Order order = pendingOrder();
        when(orderRepository.findByIdAndUserId(order.getId(), USER_ID))
            .thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        cancelOrderUseCase.execute(order.getId(), USER_ID);

        verify(eventPublisher).publishEvent(any(OrderCancelledEvent.class));
    }

    @Test
    void shouldThrowWhenOrderNotFound() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findByIdAndUserId(orderId, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cancelOrderUseCase.execute(orderId, USER_ID))
            .isInstanceOf(NotFoundException.class);

        verify(stockPort, never()).releaseStock(any(), anyInt());
    }

    @Test
    void shouldThrowWhenOrderIsAlreadyPaid() {
        Order order = pendingOrder();
        order.advanceStatus(OrderStatus.PAID);
        when(orderRepository.findByIdAndUserId(order.getId(), USER_ID))
            .thenReturn(Optional.of(order));

        assertThatThrownBy(() -> cancelOrderUseCase.execute(order.getId(), USER_ID))
            .isInstanceOf(BusinessException.class);

        verify(stockPort, never()).releaseStock(any(), anyInt());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenOrderIsShipped() {
        Order order = pendingOrder();
        order.advanceStatus(OrderStatus.PAID);
        order.advanceStatus(OrderStatus.PROCESSING);
        order.advanceStatus(OrderStatus.SHIPPED);
        when(orderRepository.findByIdAndUserId(order.getId(), USER_ID))
            .thenReturn(Optional.of(order));

        assertThatThrownBy(() -> cancelOrderUseCase.execute(order.getId(), USER_ID))
            .isInstanceOf(BusinessException.class);

        verify(stockPort, never()).releaseStock(any(), anyInt());
    }

    @Test
    void shouldReleaseStockForAllItemsOnCancel() {
        UUID productB = UUID.randomUUID();
        Order order = Order.place(USER_ID, List.of(
            new OrderItem(PRODUCT_ID, "Notebook", new BigDecimal("99.90"), 2),
            new OrderItem(productB,   "Mouse",    new BigDecimal("49.90"), 3)
        ), new ShippingAddress("Rua A", "1", null, "SP", "SP", "01310-100", "BR"));

        when(orderRepository.findByIdAndUserId(order.getId(), USER_ID))
            .thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        cancelOrderUseCase.execute(order.getId(), USER_ID);

        verify(stockPort).releaseStock(PRODUCT_ID, 2);
        verify(stockPort).releaseStock(productB, 3);
    }
}
