package com.ecommerce.payment.infrastructure.redis;

import com.ecommerce.payment.application.port.IdempotencyPort;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
class RedisIdempotencyAdapter implements IdempotencyPort {

    private static final String PREFIX = "payment:idempotency:";
    private static final Duration TTL  = Duration.ofDays(30);

    private final StringRedisTemplate redis;

    @Override
    public boolean isAlreadyProcessed(String eventId) {
        return Boolean.TRUE.equals(redis.hasKey(PREFIX + eventId));
    }

    @Override
    public void markAsProcessed(String eventId) {
        redis.opsForValue().set(PREFIX + eventId, "1", TTL);
    }
}
