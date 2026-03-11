package com.ecommerce.cart.application.usecase;

import com.ecommerce.cart.application.command.AddItemCommand;
import com.ecommerce.cart.application.dto.ProductInfo;
import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.application.port.ProductCatalogPort;
import com.ecommerce.cart.domain.Cart;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddItemToCartUseCase {

    private final CartRepository cartRepository;
    private final ProductCatalogPort productCatalogPort;

    public Cart execute(AddItemCommand command) {
        if (command.quantity() <= 0) {
            throw new BusinessException("INVALID_QUANTITY", "quantity deve ser maior que zero");
        }

        Cart cart = cartRepository.findByUserId(command.userId())
            .orElseGet(() -> Cart.empty(command.userId()));

        ProductInfo product = productCatalogPort.findById(command.productId());

        Cart updated = cart.addItem(
            product.id(),
            product.name(),
            product.unitPrice(),
            command.quantity()
        );

        return cartRepository.save(updated);
    }
}
