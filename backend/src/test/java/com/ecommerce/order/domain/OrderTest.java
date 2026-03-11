package com.ecommerce.order.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class OrderTest {

    private static final UUID USER_ID = UUID.randomUUID();

    private ShippingAddress address() {
        return new ShippingAddress("Rua A", "1", null, "São Paulo", "SP", "01310-100", "BR");
    }

    private OrderItem item(String name, BigDecimal price, int qty) {
        return new OrderItem(UUID.randomUUID(), name, price, qty);
    }

    // ── criação ───────────────────────────────────────────────────────────────

    @Test
    void shouldCreateOrderWithPendingStatus() {
        Order order = Order.place(USER_ID, List.of(item("Notebook", new BigDecimal("99.90"), 1)), address());

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(order.getUserId()).isEqualTo(USER_ID);
        assertThat(order.getId()).isNotNull();
        assertThat(order.getCreatedAt()).isNotNull();
    }

    @Test
    void shouldThrowWhenCreatingOrderWithNoItems() {
        assertThatThrownBy(() -> Order.place(USER_ID, List.of(), address()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenCreatingOrderWithNullItems() {
        assertThatThrownBy(() -> Order.place(USER_ID, null, address()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenCreatingOrderWithNullAddress() {
        assertThatThrownBy(() ->
            Order.place(USER_ID, List.of(item("Notebook", new BigDecimal("99.90"), 1)), null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenCreatingOrderWithNullUserId() {
        assertThatThrownBy(() ->
            Order.place(null, List.of(item("Notebook", new BigDecimal("99.90"), 1)), address()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ── total ─────────────────────────────────────────────────────────────────

    @Test
    void shouldCalculateTotalFromItems() {
        Order order = Order.place(USER_ID, List.of(
            item("Notebook", new BigDecimal("100.00"), 2),
            item("Mouse",    new BigDecimal("50.00"),  1)
        ), address());

        assertThat(order.getTotal()).isEqualByComparingTo("250.00");
    }

    @Test
    void shouldSnapshotItemsAtCreationTime() {
        OrderItem original = item("Notebook", new BigDecimal("99.90"), 2);
        Order order = Order.place(USER_ID, List.of(original), address());

        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getItems().get(0).unitPrice()).isEqualByComparingTo("99.90");
    }

    // ── transições de status válidas ──────────────────────────────────────────

    @Test
    void shouldTransitionFromPendingToPaid() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.advanceStatus(OrderStatus.PAID);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
    }

    @Test
    void shouldTransitionFromPaidToProcessing() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.advanceStatus(OrderStatus.PAID);
        order.advanceStatus(OrderStatus.PROCESSING);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.PROCESSING);
    }

    @Test
    void shouldTransitionFromProcessingToShipped() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.advanceStatus(OrderStatus.PAID);
        order.advanceStatus(OrderStatus.PROCESSING);
        order.advanceStatus(OrderStatus.SHIPPED);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void shouldTransitionFromShippedToDelivered() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.advanceStatus(OrderStatus.PAID);
        order.advanceStatus(OrderStatus.PROCESSING);
        order.advanceStatus(OrderStatus.SHIPPED);
        order.advanceStatus(OrderStatus.DELIVERED);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.DELIVERED);
    }

    // ── transições de status inválidas ────────────────────────────────────────

    @Test
    void shouldThrowWhenSkippingStatus() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());

        assertThatThrownBy(() -> order.advanceStatus(OrderStatus.PROCESSING))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowWhenGoingBackward() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.advanceStatus(OrderStatus.PAID);

        assertThatThrownBy(() -> order.advanceStatus(OrderStatus.PENDING))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowWhenAdvancingFromDelivered() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.advanceStatus(OrderStatus.PAID);
        order.advanceStatus(OrderStatus.PROCESSING);
        order.advanceStatus(OrderStatus.SHIPPED);
        order.advanceStatus(OrderStatus.DELIVERED);

        assertThatThrownBy(() -> order.advanceStatus(OrderStatus.PAID))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowWhenAdvancingFromCancelled() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.cancel();

        assertThatThrownBy(() -> order.advanceStatus(OrderStatus.PAID))
            .isInstanceOf(IllegalStateException.class);
    }

    // ── cancelamento ──────────────────────────────────────────────────────────

    @Test
    void shouldCancelPendingOrder() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.cancel();

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void shouldThrowWhenCancellingNonPendingOrder() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.advanceStatus(OrderStatus.PAID);

        assertThatThrownBy(order::cancel)
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowWhenCancellingAlreadyCancelledOrder() {
        Order order = Order.place(USER_ID, List.of(item("Prod", new BigDecimal("10.00"), 1)), address());
        order.cancel();

        assertThatThrownBy(order::cancel)
            .isInstanceOf(IllegalStateException.class);
    }
}
