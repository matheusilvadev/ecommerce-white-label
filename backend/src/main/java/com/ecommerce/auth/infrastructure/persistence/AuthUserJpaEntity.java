package com.ecommerce.auth.infrastructure.persistence;

import com.ecommerce.auth.domain.AuthUser;
import com.ecommerce.auth.domain.Role;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "auth_users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class AuthUserJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    static AuthUserJpaEntity fromDomain(AuthUser user) {
        var entity = new AuthUserJpaEntity();
        entity.id           = user.getId();
        entity.email        = user.getEmail();
        entity.passwordHash = user.getPasswordHash();
        entity.role         = user.getRole();
        entity.createdAt    = user.getCreatedAt();
        entity.updatedAt    = user.getUpdatedAt();
        return entity;
    }

    AuthUser toDomain() {
        return AuthUser.reconstitute(id, email, passwordHash, role, createdAt, updatedAt);
    }
}
