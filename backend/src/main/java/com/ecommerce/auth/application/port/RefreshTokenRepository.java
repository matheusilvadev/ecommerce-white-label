package com.ecommerce.auth.application.port;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    void save(String token, UUID userId, Instant expiresAt);
    Optional<UUID> findUserIdByToken(String token);
    void deleteByToken(String token);
}
