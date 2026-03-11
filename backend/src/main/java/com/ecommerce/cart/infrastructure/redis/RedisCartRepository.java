package com.ecommerce.cart.infrastructure.redis;

import com.ecommerce.cart.application.port.CartRepository;
import com.ecommerce.cart.domain.Cart;
import com.ecommerce.cart.domain.CartItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RedisCartRepository implements CartRepository {

    private static final String KEY_PREFIX = "cart:";
    private static final Duration TTL      = Duration.ofDays(7);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper        objectMapper;

    @Override
    public Optional<Cart> findByUserId(UUID userId) {
        String json = redisTemplate.opsForValue().get(key(userId));
        if (json == null) return Optional.empty();
        try {
            CartRedisDto dto = objectMapper.readValue(json, CartRedisDto.class);
            return Optional.of(toCart(dto));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Cart save(Cart cart) {
        try {
            String json = objectMapper.writeValueAsString(toDto(cart));
            redisTemplate.opsForValue().set(key(cart.getUserId()), json, TTL);
        } catch (Exception e) {
            throw new IllegalStateException("Erro ao persistir carrinho no Redis", e);
        }
        return cart;
    }

    // ── conversão ─────────────────────────────────────────────────────────────

    private Cart toCart(CartRedisDto dto) {
        List<CartItem> items = dto.items().stream()
            .map(i -> new CartItem(
                UUID.fromString(i.productId()),
                i.productName(),
                new BigDecimal(i.unitPrice()),
                i.quantity()))
            .toList();
        return Cart.reconstitute(UUID.fromString(dto.userId()), items);
    }

    private CartRedisDto toDto(Cart cart) {
        List<CartItemRedisDto> items = cart.getItems().stream()
            .map(i -> new CartItemRedisDto(
                i.productId().toString(),
                i.productName(),
                i.unitPrice().toPlainString(),
                i.quantity()))
            .toList();
        return new CartRedisDto(cart.getUserId().toString(), items);
    }

    private String key(UUID userId) {
        return KEY_PREFIX + userId;
    }

    // ── DTOs internos para serialização ───────────────────────────────────────

    record CartRedisDto(String userId, List<CartItemRedisDto> items) {}
    record CartItemRedisDto(String productId, String productName, String unitPrice, int quantity) {}
}
