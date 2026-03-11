package com.ecommerce.cart.application.usecase;

import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.domain.Cart;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClearCartUseCase {

    private final CartRepository cartRepository;

    public void execute(UUID userId) {
        cartRepository.findByUserId(userId).ifPresent(cart ->
            cartRepository.save(cart.clear())
        );
    }
}
