package com.ecommerce.order.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO com os dados do item do carrinho necessários para criar um pedido.
 * Evita dependência direta na entidade Cart do módulo cart.
 */
public record CartItemSnapshot(UUID productId, String productName, BigDecimal unitPrice, int quantity) {}
