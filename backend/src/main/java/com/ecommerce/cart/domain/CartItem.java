package com.ecommerce.cart.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Value Object — item do carrinho.
 * Imutável: operações de modificação retornam nova instância.
 * Zero dependências de framework.
 */
public record CartItem(UUID productId, String productName, BigDecimal unitPrice, int quantity) {

    public CartItem {
        if (productId == null) throw new IllegalArgumentException("productId não pode ser nulo");
        if (productName == null || productName.isBlank()) throw new IllegalArgumentException("productName não pode ser nulo ou vazio");
        if (unitPrice == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("unitPrice não pode ser nulo ou negativo");
        if (quantity <= 0) throw new IllegalArgumentException("quantity deve ser positivo");
    }

    public CartItem withQuantity(int newQuantity) {
        return new CartItem(productId, productName, unitPrice, newQuantity);
    }

    public CartItem incrementBy(int qty) {
        return new CartItem(productId, productName, unitPrice, this.quantity + qty);
    }

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
