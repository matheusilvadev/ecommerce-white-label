package com.ecommerce.user.application.dto;

import java.time.Instant;
import java.util.UUID;

public record UserSummary(
    UUID    id,
    String  email,
    String  name,
    String  phone,
    String  role,
    boolean emailVerified,
    Instant createdAt
) {}
