package com.ecommerce.cart.application.usecase;

import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.domain.Cart;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RemoveItemFromCartUseCase {

    private final CartRepository cartRepository;

    public Cart execute(UUID userId, UUID productId) {
        Optional<Cart> existing = cartRepository.findByUserId(userId);
        if (existing.isEmpty()) {
            return Cart.empty(userId);
        }
        Cart updated = existing.get().removeItem(productId);
        return cartRepository.save(updated);
    }
}
