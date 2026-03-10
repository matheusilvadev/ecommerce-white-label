package com.ecommerce.auth.application;

import java.time.Duration;

final class TokenConstants {
    static final Duration REFRESH_TOKEN_DURATION = Duration.ofDays(7);

    private TokenConstants() {}
}
