package com.ecommerce.user.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio — perfil do usuário.
 * Zero dependências de framework.
 * ID compartilhado com AuthUser (mesma identidade de negócio).
 */
public class User {

    private final UUID id;
    private final String email;
    private String name;
    private String phone;
    private final Instant createdAt;
    private Instant updatedAt;

    private User(UUID id, String email, String name, String phone,
                 Instant createdAt, Instant updatedAt) {
        this.id        = id;
        this.email     = email;
        this.name      = name;
        this.phone     = phone;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /** Cria um perfil vazio a partir do evento de registro. */
    public static User createFromRegistration(UUID id, String email) {
        if (id == null) {
            throw new IllegalArgumentException("id não pode ser nulo");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email não pode ser nulo ou vazio");
        }
        Instant now = Instant.now();
        return new User(id, email.trim(), null, null, now, now);
    }

    /** Reconstrói a entidade a partir de dados persistidos (uso exclusivo dos adaptadores). */
    public static User reconstitute(UUID id, String email, String name, String phone,
                                    Instant createdAt, Instant updatedAt) {
        return new User(id, email, name, phone, createdAt, updatedAt);
    }

    // ── Comportamento ────────────────────────────────────────────────────────

    public void updateProfile(String name, String phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("nome não pode ser nulo ou vazio");
        }
        this.name      = name.trim();
        this.phone     = phone;
        this.updatedAt = Instant.now();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public UUID getId()          { return id; }
    public String getEmail()     { return email; }
    public String getName()      { return name; }
    public String getPhone()     { return phone; }
    public Instant getCreatedAt(){ return createdAt; }
    public Instant getUpdatedAt(){ return updatedAt; }
}
