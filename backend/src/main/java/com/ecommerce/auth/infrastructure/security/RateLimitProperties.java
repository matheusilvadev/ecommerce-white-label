package com.ecommerce.auth.infrastructure.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "auth.rate-limit")
public class RateLimitProperties {
    private int capacity = 5;
    private long refillDurationSeconds = 60;
}
