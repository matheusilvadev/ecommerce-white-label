package com.ecommerce.order.infrastructure.jpa;

import com.ecommerce.order.domain.OrderItem;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "order_items")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class OrderItemJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderJpaEntity order;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    static OrderItemJpaEntity fromDomain(OrderItem item, OrderJpaEntity orderEntity) {
        var entity        = new OrderItemJpaEntity();
        entity.id          = UUID.randomUUID();
        entity.order       = orderEntity;
        entity.productId   = item.productId();
        entity.productName = item.productName();
        entity.unitPrice   = item.unitPrice();
        entity.quantity    = item.quantity();
        return entity;
    }

    OrderItem toDomain() {
        return new OrderItem(productId, productName, unitPrice, quantity);
    }
}
