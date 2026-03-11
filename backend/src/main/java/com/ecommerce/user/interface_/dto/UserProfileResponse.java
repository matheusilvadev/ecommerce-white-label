package com.ecommerce.user.interface_.dto;

import com.ecommerce.user.domain.User;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(
    UUID    id,
    String  email,
    String  name,
    String  phone,
    String  role,
    boolean emailVerified,
    Instant createdAt,
    Instant updatedAt
) {
    public static UserProfileResponse from(User user, String role) {
        return new UserProfileResponse(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getPhone(),
            role,
            user.isEmailVerified(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}
