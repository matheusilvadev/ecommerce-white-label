package com.ecommerce.cart.interface_.dto;

import com.ecommerce.cart.domain.Cart;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CartResponse(
    UUID                  userId,
    List<CartItemResponse> items,
    BigDecimal            total
) {
    public static CartResponse from(Cart cart) {
        return new CartResponse(
            cart.getUserId(),
            cart.getItems().stream().map(CartItemResponse::from).toList(),
            cart.total()
        );
    }
}
