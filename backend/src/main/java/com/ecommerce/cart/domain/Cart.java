package com.ecommerce.cart.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Entidade de domínio — carrinho de compras.
 * Imutável: operações retornam nova instância de Cart.
 * Persistida em Redis via adaptador de infraestrutura.
 * Zero dependências de framework.
 */
public class Cart {

    private final UUID userId;
    private final List<CartItem> items;

    private Cart(UUID userId, List<CartItem> items) {
        this.userId = userId;
        this.items  = Collections.unmodifiableList(new ArrayList<>(items));
    }

    public static Cart empty(UUID userId) {
        if (userId == null) throw new IllegalArgumentException("userId não pode ser nulo");
        return new Cart(userId, List.of());
    }

    public static Cart reconstitute(UUID userId, List<CartItem> items) {
        if (userId == null) throw new IllegalArgumentException("userId não pode ser nulo");
        return new Cart(userId, items != null ? items : List.of());
    }

    // ── comportamento ─────────────────────────────────────────────────────────

    public Cart addItem(UUID productId, String productName, BigDecimal unitPrice, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("quantity deve ser positivo");

        List<CartItem> updated = new ArrayList<>(items);
        Optional<CartItem> existing = findItem(productId);

        if (existing.isPresent()) {
            updated.removeIf(i -> i.productId().equals(productId));
            updated.add(existing.get().incrementBy(quantity));
        } else {
            updated.add(new CartItem(productId, productName, unitPrice, quantity));
        }

        return new Cart(userId, updated);
    }

    public Cart removeItem(UUID productId) {
        List<CartItem> updated = new ArrayList<>(items);
        updated.removeIf(i -> i.productId().equals(productId));
        return new Cart(userId, updated);
    }

    public Cart updateItemQuantity(UUID productId, int quantity) {
        if (quantity < 0) throw new IllegalArgumentException("quantity não pode ser negativo");

        CartItem item = findItem(productId)
            .orElseThrow(() -> new IllegalArgumentException("Item não encontrado no carrinho: " + productId));

        if (quantity == 0) {
            return removeItem(productId);
        }

        List<CartItem> updated = new ArrayList<>(items);
        updated.replaceAll(i -> i.productId().equals(productId) ? item.withQuantity(quantity) : i);
        return new Cart(userId, updated);
    }

    public Cart clear() {
        return new Cart(userId, List.of());
    }

    // ── consultas ─────────────────────────────────────────────────────────────

    public Optional<CartItem> findItem(UUID productId) {
        return items.stream().filter(i -> i.productId().equals(productId)).findFirst();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public BigDecimal total() {
        return items.stream()
            .map(CartItem::subtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ── getters ───────────────────────────────────────────────────────────────

    public UUID           getUserId() { return userId; }
    public List<CartItem> getItems()  { return items; }
}
