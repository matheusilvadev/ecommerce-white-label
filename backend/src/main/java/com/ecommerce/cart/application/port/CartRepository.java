package com.ecommerce.cart.application.port;

import com.ecommerce.cart.domain.Cart;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository {
    Optional<Cart> findByUserId(UUID userId);
    Cart save(Cart cart);
}
