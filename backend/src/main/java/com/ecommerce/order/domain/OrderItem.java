package com.ecommerce.order.domain;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Value Object — snapshot de item no momento da criação do pedido.
 * Preço e nome são imutáveis — não refletem mudanças posteriores no catálogo.
 */
public record OrderItem(UUID productId, String productName, BigDecimal unitPrice, int quantity) {

    public OrderItem {
        if (productId   == null)                               throw new IllegalArgumentException("productId não pode ser nulo");
        if (productName == null || productName.isBlank())      throw new IllegalArgumentException("productName não pode ser nulo ou vazio");
        if (unitPrice   == null || unitPrice.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("unitPrice inválido");
        if (quantity    <= 0)                                  throw new IllegalArgumentException("quantity deve ser positivo");
    }

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
