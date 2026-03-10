package com.ecommerce.auth.application.port;

import com.ecommerce.auth.domain.AuthUser;

import java.util.UUID;

public interface JwtPort {
    String generateAccessToken(AuthUser user);

    /** Extrai o userId do token. Lança exceção se o token for inválido ou expirado. */
    UUID extractUserId(String token);
}
