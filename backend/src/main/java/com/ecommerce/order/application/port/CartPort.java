package com.ecommerce.order.application.port;

import com.ecommerce.order.application.dto.CartItemSnapshot;

import java.util.List;
import java.util.UUID;

/**
 * Port para acessar o carrinho do usuário a partir do módulo order.
 * Implementado por CartAdapter na infraestrutura.
 */
public interface CartPort {
    List<CartItemSnapshot> getItems(UUID userId);
    void clearCart(UUID userId);
}
