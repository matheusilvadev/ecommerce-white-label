package com.ecommerce.support;

import com.ecommerce.auth.domain.AuthUser;
import com.ecommerce.auth.domain.Role;

/**
 * Factory de dados de teste para AuthUser.
 * Centraliza a criação de entidades válidas nos testes,
 * evitando repetição e tornando os testes resilientes a mudanças no construtor.
 */
public final class AuthUserTestFactory {

    // Hash bcrypt correspondente a "StrongPass1!" — nunca usar em produção
    private static final String DEFAULT_PASSWORD_HASH =
        "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    private AuthUserTestFactory() {}

    /** Usuário BUYER válido com dados padrão. */
    public static AuthUser valid() {
        return AuthUser.create("user@test.com", DEFAULT_PASSWORD_HASH, Role.BUYER);
    }

    /** Usuário BUYER com email customizado. */
    public static AuthUser withEmail(String email) {
        return AuthUser.create(email, DEFAULT_PASSWORD_HASH, Role.BUYER);
    }

    /** Usuário ADMIN válido. */
    public static AuthUser admin() {
        return AuthUser.create("admin@test.com", DEFAULT_PASSWORD_HASH, Role.ADMIN);
    }

    /** Usuário BUYER com hash de senha customizado. */
    public static AuthUser withPasswordHash(String passwordHash) {
        return AuthUser.create("user@test.com", passwordHash, Role.BUYER);
    }
}
