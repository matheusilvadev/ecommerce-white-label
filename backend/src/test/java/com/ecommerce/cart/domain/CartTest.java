package com.ecommerce.cart.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class CartTest {

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID PRODUCT_ID = UUID.randomUUID();
    private static final BigDecimal PRICE = new BigDecimal("99.90");

    // ── criação ───────────────────────────────────────────────────────────────

    @Test
    void shouldCreateEmptyCart() {
        Cart cart = Cart.empty(USER_ID);

        assertThat(cart.getUserId()).isEqualTo(USER_ID);
        assertThat(cart.getItems()).isEmpty();
        assertThat(cart.isEmpty()).isTrue();
    }

    @Test
    void shouldThrowWhenUserIdIsNull() {
        assertThatThrownBy(() -> Cart.empty(null))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ── addItem ───────────────────────────────────────────────────────────────

    @Test
    void shouldAddItemToEmptyCart() {
        Cart cart = Cart.empty(USER_ID).addItem(PRODUCT_ID, "Notebook", PRICE, 2);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).quantity()).isEqualTo(2);
        assertThat(cart.getItems().get(0).productName()).isEqualTo("Notebook");
    }

    @Test
    void shouldIncrementQuantityWhenAddingExistingProduct() {
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 2)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 3);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).quantity()).isEqualTo(5);
    }

    @Test
    void shouldAddMultipleDifferentProducts() {
        UUID product2 = UUID.randomUUID();
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 1)
            .addItem(product2, "Mouse", new BigDecimal("49.90"), 2);

        assertThat(cart.getItems()).hasSize(2);
    }

    @Test
    void shouldThrowWhenAddingItemWithZeroQuantity() {
        assertThatThrownBy(() -> Cart.empty(USER_ID).addItem(PRODUCT_ID, "Notebook", PRICE, 0))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenAddingItemWithNegativeQuantity() {
        assertThatThrownBy(() -> Cart.empty(USER_ID).addItem(PRODUCT_ID, "Notebook", PRICE, -1))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ── removeItem ────────────────────────────────────────────────────────────

    @Test
    void shouldRemoveExistingItem() {
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 2)
            .removeItem(PRODUCT_ID);

        assertThat(cart.getItems()).isEmpty();
        assertThat(cart.isEmpty()).isTrue();
    }

    @Test
    void shouldBeNoOpWhenRemovingNonExistentItem() {
        Cart cart = Cart.empty(USER_ID);

        assertThatCode(() -> cart.removeItem(PRODUCT_ID)).doesNotThrowAnyException();
        assertThat(cart.removeItem(PRODUCT_ID).getItems()).isEmpty();
    }

    @Test
    void shouldNotRemoveOtherItemsWhenRemovingOne() {
        UUID product2 = UUID.randomUUID();
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 1)
            .addItem(product2, "Mouse", new BigDecimal("49.90"), 1)
            .removeItem(PRODUCT_ID);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).productId()).isEqualTo(product2);
    }

    // ── updateItemQuantity ────────────────────────────────────────────────────

    @Test
    void shouldUpdateItemQuantity() {
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 2)
            .updateItemQuantity(PRODUCT_ID, 5);

        assertThat(cart.getItems().get(0).quantity()).isEqualTo(5);
    }

    @Test
    void shouldRemoveItemWhenQuantitySetToZero() {
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 2)
            .updateItemQuantity(PRODUCT_ID, 0);

        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    void shouldThrowWhenUpdatingQuantityToNegative() {
        Cart cart = Cart.empty(USER_ID).addItem(PRODUCT_ID, "Notebook", PRICE, 2);

        assertThatThrownBy(() -> cart.updateItemQuantity(PRODUCT_ID, -1))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenUpdatingNonExistentItem() {
        Cart cart = Cart.empty(USER_ID);

        assertThatThrownBy(() -> cart.updateItemQuantity(PRODUCT_ID, 3))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ── clear ─────────────────────────────────────────────────────────────────

    @Test
    void shouldClearAllItems() {
        UUID product2 = UUID.randomUUID();
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", PRICE, 2)
            .addItem(product2, "Mouse", new BigDecimal("49.90"), 1)
            .clear();

        assertThat(cart.getItems()).isEmpty();
    }

    @Test
    void shouldBeIdempotentToClear() {
        Cart cart = Cart.empty(USER_ID).clear();

        assertThat(cart.getItems()).isEmpty();
    }

    // ── total ─────────────────────────────────────────────────────────────────

    @Test
    void shouldCalculateTotal() {
        UUID product2 = UUID.randomUUID();
        Cart cart = Cart.empty(USER_ID)
            .addItem(PRODUCT_ID, "Notebook", new BigDecimal("100.00"), 2)
            .addItem(product2, "Mouse", new BigDecimal("50.00"), 1);

        assertThat(cart.total()).isEqualByComparingTo("250.00");
    }

    @Test
    void shouldReturnZeroTotalForEmptyCart() {
        assertThat(Cart.empty(USER_ID).total()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    // ── findItem ──────────────────────────────────────────────────────────────

    @Test
    void shouldFindExistingItem() {
        Cart cart = Cart.empty(USER_ID).addItem(PRODUCT_ID, "Notebook", PRICE, 2);

        assertThat(cart.findItem(PRODUCT_ID)).isPresent();
        assertThat(cart.findItem(PRODUCT_ID).get().productName()).isEqualTo("Notebook");
    }

    @Test
    void shouldReturnEmptyWhenItemNotFound() {
        assertThat(Cart.empty(USER_ID).findItem(PRODUCT_ID)).isEmpty();
    }
}
