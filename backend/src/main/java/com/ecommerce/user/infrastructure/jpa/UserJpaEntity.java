package com.ecommerce.user.infrastructure.jpa;

import com.ecommerce.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class UserJpaEntity {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(length = 150)
    private String name;

    @Column(length = 30)
    private String phone;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    static UserJpaEntity fromDomain(User user) {
        var entity = new UserJpaEntity();
        entity.id        = user.getId();
        entity.email     = user.getEmail();
        entity.name      = user.getName();
        entity.phone     = user.getPhone();
        entity.createdAt = user.getCreatedAt();
        entity.updatedAt = user.getUpdatedAt();
        return entity;
    }

    User toDomain() {
        return User.reconstitute(id, email, name, phone, createdAt, updatedAt);
    }
}
