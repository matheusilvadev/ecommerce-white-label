package com.ecommerce.cart.interface_;

import com.ecommerce.cart.application.command.AddItemCommand;
import com.ecommerce.cart.application.command.UpdateItemCommand;
import com.ecommerce.cart.application.usecase.*;
import com.ecommerce.cart.domain.Cart;
import com.ecommerce.cart.interface_.dto.AddItemRequest;
import com.ecommerce.cart.interface_.dto.CartResponse;
import com.ecommerce.cart.interface_.dto.UpdateItemRequest;
import com.ecommerce.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

import java.util.UUID;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final GetCartUseCase            getCartUseCase;
    private final AddItemToCartUseCase      addItemToCartUseCase;
    private final RemoveItemFromCartUseCase removeItemFromCartUseCase;
    private final UpdateItemQuantityUseCase updateItemQuantityUseCase;
    private final ClearCartUseCase          clearCartUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
        @AuthenticationPrincipal UUID userId
    ) {
        if (userId == null) {
            return ResponseEntity.ok(ApiResponse.success(
                new CartResponse(null, List.of(), BigDecimal.ZERO)));
        }
        Cart cart = getCartUseCase.execute(userId);
        return ResponseEntity.ok(ApiResponse.success(CartResponse.from(cart)));
    }

    @PostMapping("/items")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
        @AuthenticationPrincipal UUID userId,
        @Valid @RequestBody AddItemRequest request
    ) {
        Cart cart = addItemToCartUseCase.execute(
            new AddItemCommand(userId, request.productId(), request.quantity()));
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(CartResponse.from(cart)));
    }

    @PutMapping("/items/{productId}")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<CartResponse>> updateItem(
        @AuthenticationPrincipal UUID userId,
        @PathVariable UUID productId,
        @Valid @RequestBody UpdateItemRequest request
    ) {
        Cart cart = updateItemQuantityUseCase.execute(
            new UpdateItemCommand(userId, productId, request.quantity()));
        return ResponseEntity.ok(ApiResponse.success(CartResponse.from(cart)));
    }

    @DeleteMapping("/items/{productId}")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<Void> removeItem(
        @AuthenticationPrincipal UUID userId,
        @PathVariable UUID productId
    ) {
        removeItemFromCartUseCase.execute(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<Void> clearCart(
        @AuthenticationPrincipal UUID userId
    ) {
        clearCartUseCase.execute(userId);
        return ResponseEntity.noContent().build();
    }
}
