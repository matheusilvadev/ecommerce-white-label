package com.ecommerce.order.interface_.dto;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.ShippingAddress;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
    UUID                   id,
    UUID                   userId,
    OrderStatus            status,
    List<OrderItemResponse> items,
    ShippingAddress        shippingAddress,
    BigDecimal             total,
    Instant                createdAt,
    Instant                updatedAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.getId(),
            order.getUserId(),
            order.getStatus(),
            order.getItems().stream().map(OrderItemResponse::from).toList(),
            order.getShippingAddress(),
            order.getTotal(),
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }
}
