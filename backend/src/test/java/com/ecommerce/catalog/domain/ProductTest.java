package com.ecommerce.catalog.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Testa os invariantes da entidade de domínio Product.
 * Zero dependências de framework — JUnit puro.
 */
class ProductTest {

    private static final Money PRICE       = Money.of(new BigDecimal("99.90"), "BRL");
    private static final UUID  CATEGORY_ID = UUID.randomUUID();

    // ── criação ───────────────────────────────────────────────────────────────

    @Test
    void shouldCreateProductWithValidFields() {
        Product product = Product.create("Notebook Gamer", "Descrição do produto", PRICE, CATEGORY_ID);

        assertThat(product.getId()).isNotNull();
        assertThat(product.getName()).isEqualTo("Notebook Gamer");
        assertThat(product.getDescription()).isEqualTo("Descrição do produto");
        assertThat(product.getPrice()).isEqualTo(PRICE);
        assertThat(product.getCategoryId()).isEqualTo(CATEGORY_ID);
        assertThat(product.getCreatedAt()).isNotNull();
        assertThat(product.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldGenerateSlugFromName() {
        Product product = Product.create("Notebook Gamer Pro", "Desc", PRICE, CATEGORY_ID);

        assertThat(product.getSlug()).isEqualTo("notebook-gamer-pro");
    }

    @Test
    void slugShouldNormalizeAccentsAndSpecialChars() {
        Product product = Product.create("Câmera Fotográfica 4K", "Desc", PRICE, CATEGORY_ID);

        assertThat(product.getSlug()).isEqualTo("camera-fotografica-4k");
    }

    @Test
    void createdAtAndUpdatedAtShouldBeEqualOnCreation() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        assertThat(product.getCreatedAt()).isEqualTo(product.getUpdatedAt());
    }

    @Test
    void shouldGenerateUniqueIdForEachProduct() {
        Product p1 = Product.create("Produto A", "Desc", PRICE, CATEGORY_ID);
        Product p2 = Product.create("Produto B", "Desc", PRICE, CATEGORY_ID);

        assertThat(p1.getId()).isNotEqualTo(p2.getId());
    }

    // ── validação na criação ──────────────────────────────────────────────────

    @Test
    void shouldThrowWhenNameIsNull() {
        assertThatThrownBy(() -> Product.create(null, "Desc", PRICE, CATEGORY_ID))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("nome");
    }

    @Test
    void shouldThrowWhenNameIsBlank() {
        assertThatThrownBy(() -> Product.create("  ", "Desc", PRICE, CATEGORY_ID))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("nome");
    }

    @Test
    void shouldThrowWhenPriceIsNull() {
        assertThatThrownBy(() -> Product.create("Notebook", "Desc", null, CATEGORY_ID))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("preço");
    }

    @Test
    void shouldThrowWhenCategoryIdIsNull() {
        assertThatThrownBy(() -> Product.create("Notebook", "Desc", PRICE, null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("categoria");
    }

    @Test
    void shouldAllowNullDescription() {
        assertThatCode(() -> Product.create("Notebook", null, PRICE, CATEGORY_ID))
            .doesNotThrowAnyException();
    }

    // ── active / deactivate ───────────────────────────────────────────────────

    @Test
    void shouldBeInactiveByDefault() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        assertThat(product.isActive()).isFalse();
    }

    @Test
    void shouldActivateProduct() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        product.activate();

        assertThat(product.isActive()).isTrue();
    }

    @Test
    void shouldDeactivateProduct() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);
        product.activate();

        product.deactivate();

        assertThat(product.isActive()).isFalse();
    }

    // ── estoque ───────────────────────────────────────────────────────────────

    @Test
    void shouldHaveZeroStockByDefault() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        assertThat(product.getStockQuantity()).isZero();
    }

    @Test
    void shouldAddStock() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        product.addStock(10);

        assertThat(product.getStockQuantity()).isEqualTo(10);
    }

    @Test
    void shouldAddStockCumulatively() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        product.addStock(10);
        product.addStock(5);

        assertThat(product.getStockQuantity()).isEqualTo(15);
    }

    @Test
    void shouldThrowWhenAddingZeroStock() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        assertThatThrownBy(() -> product.addStock(0))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenAddingNegativeStock() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);

        assertThatThrownBy(() -> product.addStock(-5))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRemoveStock() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);
        product.addStock(10);

        product.removeStock(4);

        assertThat(product.getStockQuantity()).isEqualTo(6);
    }

    @Test
    void shouldThrowWhenRemovingMoreThanAvailable() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);
        product.addStock(5);

        assertThatThrownBy(() -> product.removeStock(6))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("estoque");
    }

    @Test
    void shouldThrowWhenRemovingZeroStock() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);
        product.addStock(5);

        assertThatThrownBy(() -> product.removeStock(0))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    void shouldUpdateProduct() {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);
        UUID newCategoryId = UUID.randomUUID();
        Money newPrice = Money.of(new BigDecimal("199.90"), "BRL");

        product.update("Notebook Ultra", "Nova desc", newPrice, newCategoryId);

        assertThat(product.getName()).isEqualTo("Notebook Ultra");
        assertThat(product.getDescription()).isEqualTo("Nova desc");
        assertThat(product.getPrice()).isEqualTo(newPrice);
        assertThat(product.getCategoryId()).isEqualTo(newCategoryId);
        assertThat(product.getSlug()).isEqualTo("notebook-ultra");
    }

    @Test
    void updateShouldChangeUpdatedAt() throws InterruptedException {
        Product product = Product.create("Notebook", "Desc", PRICE, CATEGORY_ID);
        Instant before = product.getUpdatedAt();
        Thread.sleep(2);

        product.update("Notebook Ultra", "Desc", PRICE, CATEGORY_ID);

        assertThat(product.getUpdatedAt()).isAfter(before);
    }
}
