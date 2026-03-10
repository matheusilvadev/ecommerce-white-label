package com.ecommerce.auth.domain;

import java.time.Instant;
import java.util.UUID;

/**
 * Entidade de domínio — zero dependências de framework.
 * Invariantes enforçadas no método de fábrica estático.
 */
public class AuthUser {

    private final UUID id;
    private final String email;
    private final String passwordHash;
    private final Role role;
    private final Instant createdAt;
    private final Instant updatedAt;

    private AuthUser(UUID id, String email, String passwordHash,
                     Role role, Instant createdAt, Instant updatedAt) {
        this.id           = id;
        this.email        = email;
        this.passwordHash = passwordHash;
        this.role         = role;
        this.createdAt    = createdAt;
        this.updatedAt    = updatedAt;
    }

    public static AuthUser create(String email, String passwordHash, Role role) {
        validate(email, passwordHash, role);
        Instant now = Instant.now();
        return new AuthUser(UUID.randomUUID(), email.trim(), passwordHash, role, now, now);
    }

    /** Reconstrói a entidade a partir de dados persistidos (uso exclusivo dos adaptadores). */
    public static AuthUser reconstitute(UUID id, String email, String passwordHash,
                                        Role role, Instant createdAt, Instant updatedAt) {
        return new AuthUser(id, email, passwordHash, role, createdAt, updatedAt);
    }

    // ── Validações ────────────────────────────────────────────────────────────

    private static void validate(String email, String passwordHash, Role role) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email não pode ser nulo ou vazio");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("passwordHash não pode ser nulo ou vazio");
        }
        if (role == null) {
            throw new IllegalArgumentException("role não pode ser nulo");
        }
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public UUID getId()            { return id; }
    public String getEmail()       { return email; }
    public String getPasswordHash(){ return passwordHash; }
    public Role getRole()          { return role; }
    public Instant getCreatedAt()  { return createdAt; }
    public Instant getUpdatedAt()  { return updatedAt; }
}
