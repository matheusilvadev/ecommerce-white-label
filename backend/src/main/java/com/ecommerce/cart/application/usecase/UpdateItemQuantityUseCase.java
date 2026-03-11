package com.ecommerce.cart.application.usecase;

import com.ecommerce.cart.application.command.UpdateItemCommand;
import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.domain.Cart;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateItemQuantityUseCase {

    private final CartRepository cartRepository;

    public Cart execute(UpdateItemCommand command) {
        if (command.quantity() < 0) {
            throw new BusinessException("INVALID_QUANTITY", "quantity não pode ser negativo");
        }

        Cart cart = cartRepository.findByUserId(command.userId())
            .orElseThrow(() -> new NotFoundException("Carrinho não encontrado"));

        if (command.quantity() > 0 && cart.findItem(command.productId()).isEmpty()) {
            throw new NotFoundException("Item não encontrado no carrinho: " + command.productId());
        }

        try {
            Cart updated = cart.updateItemQuantity(command.productId(), command.quantity());
            return cartRepository.save(updated);
        } catch (IllegalArgumentException e) {
            throw new NotFoundException("Item não encontrado no carrinho: " + command.productId());
        }
    }
}
