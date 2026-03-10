package com.ecommerce.catalog.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio — produto do catálogo.
 * Produtos nascem inativos e precisam ser ativados explicitamente.
 * Zero dependências de framework.
 */
public class Product {

    private final UUID    id;
    private       String  name;
    private       String  slug;
    private       String  description;
    private       Money   price;
    private       UUID    categoryId;
    private       int     stockQuantity;
    private       boolean active;
    private final Instant createdAt;
    private       Instant updatedAt;

    private Product(UUID id, String name, String slug, String description,
                    Money price, UUID categoryId, int stockQuantity,
                    boolean active, Instant createdAt, Instant updatedAt) {
        this.id            = id;
        this.name          = name;
        this.slug          = slug;
        this.description   = description;
        this.price         = price;
        this.categoryId    = categoryId;
        this.stockQuantity = stockQuantity;
        this.active        = active;
        this.createdAt     = createdAt;
        this.updatedAt     = updatedAt;
    }

    public static Product create(String name, String description, Money price, UUID categoryId) {
        validateName(name);
        validatePrice(price);
        validateCategoryId(categoryId);
        Instant now = Instant.now();
        return new Product(UUID.randomUUID(), name.trim(), SlugUtils.generate(name),
            description, price, categoryId, 0, false, now, now);
    }

    /** Reconstrói a partir de dados persistidos (uso exclusivo dos adaptadores). */
    public static Product reconstitute(UUID id, String name, String slug, String description,
                                       Money price, UUID categoryId, int stockQuantity,
                                       boolean active, Instant createdAt, Instant updatedAt) {
        return new Product(id, name, slug, description, price, categoryId,
            stockQuantity, active, createdAt, updatedAt);
    }

    // ── comportamento ─────────────────────────────────────────────────────────

    public void update(String name, String description, Money price, UUID categoryId) {
        validateName(name);
        validatePrice(price);
        validateCategoryId(categoryId);
        this.name        = name.trim();
        this.slug        = SlugUtils.generate(name);
        this.description = description;
        this.price       = price;
        this.categoryId  = categoryId;
        this.updatedAt   = Instant.now();
    }

    public void activate() {
        this.active    = true;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.active    = false;
        this.updatedAt = Instant.now();
    }

    public void addStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade a adicionar deve ser positiva");
        }
        this.stockQuantity += quantity;
        this.updatedAt = Instant.now();
    }

    public void removeStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("A quantidade a remover deve ser positiva");
        }
        if (quantity > this.stockQuantity) {
            throw new IllegalArgumentException(
                "Quantidade insuficiente em estoque: disponível=%d, solicitado=%d"
                    .formatted(this.stockQuantity, quantity));
        }
        this.stockQuantity -= quantity;
        this.updatedAt = Instant.now();
    }

    // ── validações ────────────────────────────────────────────────────────────

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome do produto não pode ser nulo ou vazio");
        }
    }

    private static void validatePrice(Money price) {
        if (price == null) {
            throw new IllegalArgumentException("O preço do produto não pode ser nulo");
        }
    }

    private static void validateCategoryId(UUID categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("O ID da categoria não pode ser nulo");
        }
    }

    // ── getters ───────────────────────────────────────────────────────────────

    public UUID    getId()            { return id; }
    public String  getName()          { return name; }
    public String  getSlug()          { return slug; }
    public String  getDescription()   { return description; }
    public Money   getPrice()         { return price; }
    public UUID    getCategoryId()    { return categoryId; }
    public int     getStockQuantity() { return stockQuantity; }
    public boolean isActive()         { return active; }
    public Instant getCreatedAt()     { return createdAt; }
    public Instant getUpdatedAt()     { return updatedAt; }
}
