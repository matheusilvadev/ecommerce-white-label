package com.ecommerce.auth.infrastructure.redis;

import com.ecommerce.auth.application.port.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RefreshTokenRedisAdapter implements RefreshTokenRepository {

    private static final String KEY_PREFIX = "refresh_token:";

    private final StringRedisTemplate redisTemplate;

    @Override
    public void save(String token, UUID userId, Instant expiresAt) {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        redisTemplate.opsForValue().set(KEY_PREFIX + token, userId.toString(), ttl);
    }

    @Override
    public Optional<UUID> findUserIdByToken(String token) {
        String value = redisTemplate.opsForValue().get(KEY_PREFIX + token);
        return Optional.ofNullable(value).map(UUID::fromString);
    }

    @Override
    public void deleteByToken(String token) {
        redisTemplate.delete(KEY_PREFIX + token);
    }
}
