package com.ecommerce.order.infrastructure.cart;

import com.ecommerce.cart.application.usecase.ClearCartUseCase;
import com.ecommerce.cart.application.usecase.GetCartUseCase;
import com.ecommerce.cart.domain.Cart;
import com.ecommerce.order.application.dto.CartItemSnapshot;
import com.ecommerce.order.application.port.CartPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Implementa CartPort acessando o módulo cart via use cases publicados.
 * Comunicação intra-processo — sem rede.
 */
@Component
@RequiredArgsConstructor
public class CartAdapter implements CartPort {

    private final GetCartUseCase   getCartUseCase;
    private final ClearCartUseCase clearCartUseCase;

    @Override
    public List<CartItemSnapshot> getItems(UUID userId) {
        Cart cart = getCartUseCase.execute(userId);
        return cart.getItems().stream()
            .map(i -> new CartItemSnapshot(i.productId(), i.productName(), i.unitPrice(), i.quantity()))
            .toList();
    }

    @Override
    public void clearCart(UUID userId) {
        clearCartUseCase.execute(userId);
    }
}
