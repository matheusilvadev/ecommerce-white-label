package com.ecommerce.order.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Entidade de domínio — pedido.
 * Controla as transições de status e garante invariantes do ciclo de vida.
 * Zero dependências de framework.
 */
public class Order {

    private static final Map<OrderStatus, OrderStatus> ALLOWED_TRANSITIONS = Map.of(
        OrderStatus.PENDING,    OrderStatus.PAID,
        OrderStatus.PAID,       OrderStatus.PROCESSING,
        OrderStatus.PROCESSING, OrderStatus.SHIPPED,
        OrderStatus.SHIPPED,    OrderStatus.DELIVERED
    );

    private final UUID            id;
    private final UUID            userId;
    private final List<OrderItem> items;
    private final ShippingAddress shippingAddress;
    private final BigDecimal      total;
    private       OrderStatus     status;
    private final Instant         createdAt;
    private       Instant         updatedAt;

    private Order(UUID id, UUID userId, List<OrderItem> items,
                  ShippingAddress shippingAddress, OrderStatus status,
                  Instant createdAt, Instant updatedAt) {
        this.id              = id;
        this.userId          = userId;
        this.items           = Collections.unmodifiableList(new ArrayList<>(items));
        this.shippingAddress = shippingAddress;
        this.status          = status;
        this.total           = calcTotal(items);
        this.createdAt       = createdAt;
        this.updatedAt       = updatedAt;
    }

    public static Order place(UUID userId, List<OrderItem> items, ShippingAddress shippingAddress) {
        if (userId          == null)        throw new IllegalArgumentException("userId não pode ser nulo");
        if (items           == null || items.isEmpty()) throw new IllegalArgumentException("O pedido deve ter ao menos um item");
        if (shippingAddress == null)        throw new IllegalArgumentException("shippingAddress não pode ser nulo");

        Instant now = Instant.now();
        return new Order(UUID.randomUUID(), userId, items, shippingAddress, OrderStatus.PENDING, now, now);
    }

    public static Order reconstitute(UUID id, UUID userId, List<OrderItem> items,
                                     ShippingAddress shippingAddress, OrderStatus status,
                                     Instant createdAt, Instant updatedAt) {
        return new Order(id, userId, items, shippingAddress, status, createdAt, updatedAt);
    }

    // ── comportamento ─────────────────────────────────────────────────────────

    public void advanceStatus(OrderStatus newStatus) {
        OrderStatus expected = ALLOWED_TRANSITIONS.get(this.status);
        if (expected == null || !expected.equals(newStatus)) {
            throw new IllegalStateException(
                "Transição inválida: %s → %s".formatted(this.status, newStatus));
        }
        this.status    = newStatus;
        this.updatedAt = Instant.now();
    }

    public void cancel() {
        if (this.status != OrderStatus.PENDING) {
            throw new IllegalStateException(
                "Apenas pedidos PENDING podem ser cancelados. Status atual: " + this.status);
        }
        this.status    = OrderStatus.CANCELLED;
        this.updatedAt = Instant.now();
    }

    // ── getters ───────────────────────────────────────────────────────────────

    public UUID            getId()              { return id; }
    public UUID            getUserId()          { return userId; }
    public List<OrderItem> getItems()           { return items; }
    public ShippingAddress getShippingAddress() { return shippingAddress; }
    public BigDecimal      getTotal()           { return total; }
    public OrderStatus     getStatus()          { return status; }
    public Instant         getCreatedAt()       { return createdAt; }
    public Instant         getUpdatedAt()       { return updatedAt; }

    private static BigDecimal calcTotal(List<OrderItem> items) {
        return items.stream().map(OrderItem::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
