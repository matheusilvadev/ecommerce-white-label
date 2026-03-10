package com.ecommerce.auth.application;

import java.time.Duration;

public final class TokenConstants {
    public static final Duration REFRESH_TOKEN_DURATION = Duration.ofDays(7);

    private TokenConstants() {}
}
