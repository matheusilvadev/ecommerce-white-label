package com.ecommerce.order.infrastructure.jpa;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.ShippingAddress;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class OrderJpaEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal total;

    @Column(name = "shipping_street",     nullable = false, length = 200)
    private String shippingStreet;
    @Column(name = "shipping_number",     nullable = false, length = 20)
    private String shippingNumber;
    @Column(name = "shipping_complement", length = 100)
    private String shippingComplement;
    @Column(name = "shipping_city",       nullable = false, length = 100)
    private String shippingCity;
    @Column(name = "shipping_state",      nullable = false, length = 50)
    private String shippingState;
    @Column(name = "shipping_zip_code",   nullable = false, length = 20)
    private String shippingZipCode;
    @Column(name = "shipping_country",    nullable = false, length = 10)
    private String shippingCountry;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true,
               fetch = FetchType.EAGER, mappedBy = "order")
    private List<OrderItemJpaEntity> items = new ArrayList<>();

    static OrderJpaEntity fromDomain(Order order) {
        var entity               = new OrderJpaEntity();
        entity.id                = order.getId();
        entity.userId            = order.getUserId();
        entity.status            = order.getStatus();
        entity.total             = order.getTotal();
        entity.shippingStreet    = order.getShippingAddress().street();
        entity.shippingNumber    = order.getShippingAddress().number();
        entity.shippingComplement= order.getShippingAddress().complement();
        entity.shippingCity      = order.getShippingAddress().city();
        entity.shippingState     = order.getShippingAddress().state();
        entity.shippingZipCode   = order.getShippingAddress().zipCode();
        entity.shippingCountry   = order.getShippingAddress().country();
        entity.createdAt         = order.getCreatedAt();
        entity.updatedAt         = order.getUpdatedAt();
        entity.items             = order.getItems().stream()
            .map(i -> OrderItemJpaEntity.fromDomain(i, entity))
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
        return entity;
    }

    Order toDomain() {
        ShippingAddress address = new ShippingAddress(
            shippingStreet, shippingNumber, shippingComplement,
            shippingCity, shippingState, shippingZipCode, shippingCountry);
        return Order.reconstitute(id, userId,
            items.stream().map(OrderItemJpaEntity::toDomain).toList(),
            address, status, createdAt, updatedAt);
    }
}
