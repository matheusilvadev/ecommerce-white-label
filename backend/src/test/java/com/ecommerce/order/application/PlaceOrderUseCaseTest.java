package com.ecommerce.order.application;

import com.ecommerce.order.application.command.PlaceOrderCommand;
import com.ecommerce.order.application.dto.CartItemSnapshot;
import com.ecommerce.order.application.event.OrderPlacedEvent;
import com.ecommerce.order.application.port.CartPort;
import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.application.port.StockPort;
import com.ecommerce.order.application.usecase.PlaceOrderUseCase;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.ShippingAddress;
import com.ecommerce.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaceOrderUseCaseTest {

    @Mock OrderRepository        orderRepository;
    @Mock CartPort               cartPort;
    @Mock StockPort              stockPort;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks PlaceOrderUseCase placeOrderUseCase;

    private static final UUID USER_ID = UUID.randomUUID();

    private ShippingAddress address() {
        return new ShippingAddress("Rua A", "1", null, "São Paulo", "SP", "01310-100", "BR");
    }

    private CartItemSnapshot item(String name, String price, int qty) {
        return new CartItemSnapshot(UUID.randomUUID(), name, new BigDecimal(price), qty);
    }

    @Test
    void shouldPlaceOrderSuccessfully() {
        when(cartPort.getItems(USER_ID)).thenReturn(List.of(item("Notebook", "99.90", 2)));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order order = placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address()));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getUserId()).isEqualTo(USER_ID);
        assertThat(order.getItems()).hasSize(1);
    }

    @Test
    void shouldThrowWhenCartIsEmpty() {
        when(cartPort.getItems(USER_ID)).thenReturn(List.of());

        assertThatThrownBy(() ->
            placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address())))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("vazio");

        verify(orderRepository, never()).save(any());
        verify(stockPort,        never()).reserveStock(any(), anyInt());
    }

    @Test
    void shouldReserveStockForEachItem() {
        UUID productA = UUID.randomUUID();
        UUID productB = UUID.randomUUID();
        when(cartPort.getItems(USER_ID)).thenReturn(List.of(
            new CartItemSnapshot(productA, "Notebook", new BigDecimal("99.90"), 2),
            new CartItemSnapshot(productB, "Mouse",    new BigDecimal("49.90"), 1)
        ));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address()));

        verify(stockPort).reserveStock(productA, 2);
        verify(stockPort).reserveStock(productB, 1);
    }

    @Test
    void shouldClearCartAfterPlacingOrder() {
        when(cartPort.getItems(USER_ID)).thenReturn(List.of(item("Notebook", "99.90", 1)));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address()));

        verify(cartPort).clearCart(USER_ID);
    }

    @Test
    void shouldSaveOrderToRepository() {
        when(cartPort.getItems(USER_ID)).thenReturn(List.of(item("Notebook", "99.90", 1)));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address()));

        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void shouldPublishOrderPlacedEvent() {
        when(cartPort.getItems(USER_ID)).thenReturn(List.of(item("Notebook", "99.90", 1)));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address()));

        verify(eventPublisher).publishEvent(any(OrderPlacedEvent.class));
    }

    @Test
    void shouldSnapshotPricesFromCart() {
        when(cartPort.getItems(USER_ID)).thenReturn(List.of(item("Notebook", "149.90", 3)));
        when(orderRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Order order = placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address()));

        assertThat(order.getItems().get(0).unitPrice()).isEqualByComparingTo("149.90");
        assertThat(order.getTotal()).isEqualByComparingTo("449.70");
    }

    @Test
    void shouldNotClearCartWhenStockReservationFails() {
        when(cartPort.getItems(USER_ID)).thenReturn(List.of(item("Notebook", "99.90", 10)));
        doThrow(new BusinessException("INSUFFICIENT_STOCK", "Estoque insuficiente"))
            .when(stockPort).reserveStock(any(), anyInt());

        assertThatThrownBy(() ->
            placeOrderUseCase.execute(new PlaceOrderCommand(USER_ID, address())))
            .isInstanceOf(BusinessException.class);

        verify(cartPort, never()).clearCart(any());
        verify(orderRepository, never()).save(any());
    }
}
