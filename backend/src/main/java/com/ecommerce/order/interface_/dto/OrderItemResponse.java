package com.ecommerce.order.interface_.dto;

import com.ecommerce.order.domain.OrderItem;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
    UUID       productId,
    String     productName,
    BigDecimal unitPrice,
    int        quantity,
    BigDecimal subtotal
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
            item.productId(),
            item.productName(),
            item.unitPrice(),
            item.quantity(),
            item.subtotal()
        );
    }
}
