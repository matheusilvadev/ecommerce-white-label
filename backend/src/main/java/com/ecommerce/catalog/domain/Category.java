package com.ecommerce.catalog.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio — categoria do catálogo.
 * Zero dependências de framework.
 */
public class Category {

    private final UUID    id;
    private       String  name;
    private       String  slug;
    private       boolean active;
    private final Instant createdAt;
    private       Instant updatedAt;

    private Category(UUID id, String name, String slug, boolean active,
                     Instant createdAt, Instant updatedAt) {
        this.id        = id;
        this.name      = name;
        this.slug      = slug;
        this.active    = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static Category create(String name) {
        validateName(name);
        Instant now = Instant.now();
        return new Category(UUID.randomUUID(), name.trim(), SlugUtils.generate(name),
            true, now, now);
    }

    /** Reconstrói a partir de dados persistidos (uso exclusivo dos adaptadores). */
    public static Category reconstitute(UUID id, String name, String slug, boolean active,
                                        Instant createdAt, Instant updatedAt) {
        return new Category(id, name, slug, active, createdAt, updatedAt);
    }

    // ── comportamento ─────────────────────────────────────────────────────────

    public void rename(String newName) {
        validateName(newName);
        this.name      = newName.trim();
        this.slug      = SlugUtils.generate(newName);
        this.updatedAt = Instant.now();
    }

    public void activate() {
        this.active    = true;
        this.updatedAt = Instant.now();
    }

    public void deactivate() {
        this.active    = false;
        this.updatedAt = Instant.now();
    }

    // ── validação ─────────────────────────────────────────────────────────────

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome da categoria não pode ser nulo ou vazio");
        }
    }

    // ── getters ───────────────────────────────────────────────────────────────

    public UUID    getId()        { return id; }
    public String  getName()      { return name; }
    public String  getSlug()      { return slug; }
    public boolean isActive()     { return active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
