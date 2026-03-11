package com.ecommerce.cart.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO com os dados de produto necessários para o carrinho.
 * Retornado pelo ProductCatalogPort — preço sempre vem do servidor.
 */
public record ProductInfo(UUID id, String name, BigDecimal unitPrice) {}
