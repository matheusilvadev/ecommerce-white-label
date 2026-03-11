package com.ecommerce.cart.application.port;

import com.ecommerce.cart.application.dto.ProductInfo;

import java.util.UUID;

/**
 * Port para buscar informações de produto do módulo catalog.
 * Implementado pelo adaptador de infraestrutura CatalogProductAdapter.
 */
public interface ProductCatalogPort {
    ProductInfo findById(UUID productId);
}
