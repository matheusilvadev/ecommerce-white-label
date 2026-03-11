package com.ecommerce.user.interface_.dto;

import com.ecommerce.user.application.dto.UserSummary;

import java.time.Instant;
import java.util.UUID;

public record UserSummaryResponse(
    UUID    id,
    String  email,
    String  name,
    String  phone,
    String  role,
    boolean emailVerified,
    Instant createdAt
) {
    public static UserSummaryResponse from(UserSummary summary) {
        return new UserSummaryResponse(
            summary.id(),
            summary.email(),
            summary.name(),
            summary.phone(),
            summary.role(),
            summary.emailVerified(),
            summary.createdAt()
        );
    }
}
