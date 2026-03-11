package com.ecommerce.order.application.port;

import java.util.UUID;

/**
 * Port para reservar e liberar estoque no módulo catalog.
 * Implementado por StockAdapter na infraestrutura.
 */
public interface StockPort {
    void reserveStock(UUID productId, int quantity);
    void releaseStock(UUID productId, int quantity);
}
