package com.ecommerce.cart.interface_.dto;

import com.ecommerce.cart.domain.CartItem;

import java.math.BigDecimal;
import java.util.UUID;

public record CartItemResponse(
    UUID       productId,
    String     productName,
    BigDecimal unitPrice,
    int        quantity,
    BigDecimal subtotal
) {
    public static CartItemResponse from(CartItem item) {
        return new CartItemResponse(
            item.productId(),
            item.productName(),
            item.unitPrice(),
            item.quantity(),
            item.subtotal()
        );
    }
}
