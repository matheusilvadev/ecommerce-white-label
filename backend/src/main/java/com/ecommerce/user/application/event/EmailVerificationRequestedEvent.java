package com.ecommerce.user.application.event;

import java.util.UUID;

public record EmailVerificationRequestedEvent(UUID userId, String email, String token) {}
