package com.ecommerce.order.application;

import com.ecommerce.order.application.command.UpdateOrderStatusCommand;
import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.application.usecase.UpdateOrderStatusUseCase;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateOrderStatusUseCaseTest {

    @Mock OrderRepository orderRepository;
    @InjectMocks UpdateOrderStatusUseCase updateOrderStatusUseCase;

    private static final UUID USER_ID = UUID.randomUUID();

    private Order pendingOrder() {
        return Order.place(USER_ID,
            List.of(new OrderItem(UUID.randomUUID(), "Prod", new BigDecimal("10.00"), 1)),
            new ShippingAddress("Rua A", "1", null, "SP", "SP", "01310-100", "BR"));
    }

    @Test
    void shouldAdvanceFromPendingToPaid() {
        Order order = pendingOrder();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order result = updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(order.getId(), OrderStatus.PAID));

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldAdvanceFromPaidToProcessing() {
        Order order = pendingOrder();
        order.advanceStatus(OrderStatus.PAID);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order result = updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(order.getId(), OrderStatus.PROCESSING));

        assertThat(result.getStatus()).isEqualTo(OrderStatus.PROCESSING);
    }

    @Test
    void shouldAdvanceFromProcessingToShipped() {
        Order order = pendingOrder();
        order.advanceStatus(OrderStatus.PAID);
        order.advanceStatus(OrderStatus.PROCESSING);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order result = updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(order.getId(), OrderStatus.SHIPPED));

        assertThat(result.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void shouldAdvanceFromShippedToDelivered() {
        Order order = pendingOrder();
        order.advanceStatus(OrderStatus.PAID);
        order.advanceStatus(OrderStatus.PROCESSING);
        order.advanceStatus(OrderStatus.SHIPPED);
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order result = updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(order.getId(), OrderStatus.DELIVERED));

        assertThat(result.getStatus()).isEqualTo(OrderStatus.DELIVERED);
    }

    @Test
    void shouldThrowWhenSkippingStatus() {
        Order order = pendingOrder();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(order.getId(), OrderStatus.SHIPPED)))
            .isInstanceOf(BusinessException.class);

        verify(orderRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenTryingToSetCancelledViaThisUseCase() {
        UUID anyOrderId = UUID.randomUUID();

        assertThatThrownBy(() -> updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(anyOrderId, OrderStatus.CANCELLED)))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldThrowWhenOrderNotFound() {
        UUID orderId = UUID.randomUUID();
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(orderId, OrderStatus.PAID)))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldSaveOrderAfterStatusUpdate() {
        Order order = pendingOrder();
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(order.getId(), OrderStatus.PAID));

        verify(orderRepository).save(any(Order.class));
    }
}
