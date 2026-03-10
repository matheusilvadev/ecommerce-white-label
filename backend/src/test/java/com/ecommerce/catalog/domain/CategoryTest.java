package com.ecommerce.catalog.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Testa os invariantes da entidade de domínio Category.
 * Zero dependências de framework — JUnit puro.
 */
class CategoryTest {

    @Test
    void shouldCreateCategoryWithValidName() {
        Category category = Category.create("Eletrônicos");

        assertThat(category.getId()).isNotNull();
        assertThat(category.getName()).isEqualTo("Eletrônicos");
        assertThat(category.getSlug()).isNotBlank();
        assertThat(category.getCreatedAt()).isNotNull();
        assertThat(category.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldGenerateSlugFromName() {
        Category category = Category.create("Eletronicos");

        assertThat(category.getSlug()).isEqualTo("eletronicos");
    }

    @Test
    void slugShouldBeLowercase() {
        Category category = Category.create("HELLO WORLD");

        assertThat(category.getSlug()).isEqualTo("hello-world");
    }

    @Test
    void slugShouldReplaceSpacesWithHyphens() {
        Category category = Category.create("Games e Consoles");

        assertThat(category.getSlug()).isEqualTo("games-e-consoles");
    }

    @Test
    void slugShouldNormalizeAccents() {
        Category category = Category.create("Eletrônicos");

        assertThat(category.getSlug()).isEqualTo("eletronicos");
    }

    @Test
    void slugShouldRemoveSpecialCharacters() {
        Category category = Category.create("Games & Ação");

        assertThat(category.getSlug()).isEqualTo("games-acao");
    }

    @Test
    void slugShouldCollapsMultipleHyphens() {
        Category category = Category.create("A  B   C");

        assertThat(category.getSlug()).isEqualTo("a-b-c");
    }

    @Test
    void shouldThrowWhenNameIsNull() {
        assertThatThrownBy(() -> Category.create(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("nome");
    }

    @Test
    void shouldThrowWhenNameIsBlank() {
        assertThatThrownBy(() -> Category.create("   "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("nome");
    }

    @Test
    void createdAtAndUpdatedAtShouldBeEqualOnCreation() {
        Category category = Category.create("Calçados");

        assertThat(category.getCreatedAt()).isEqualTo(category.getUpdatedAt());
    }

    @Test
    void shouldGenerateUniqueIdForEachCategory() {
        Category c1 = Category.create("Categoria A");
        Category c2 = Category.create("Categoria B");

        assertThat(c1.getId()).isNotEqualTo(c2.getId());
    }
}
