package com.ecommerce.cart.application.usecase;

import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.domain.Cart;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetCartUseCase {

    private final CartRepository cartRepository;

    public Cart execute(UUID userId) {
        return cartRepository.findByUserId(userId)
            .orElseGet(() -> Cart.empty(userId));
    }
}
