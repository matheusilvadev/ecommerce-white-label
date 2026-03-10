package com.ecommerce.auth.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Testa os invariantes da entidade de domínio AuthUser.
 * Zero dependências de framework — JUnit puro.
 */
class AuthUserTest {

    @Test
    void shouldCreateUserWithValidData() {
        AuthUser user = AuthUser.create("user@test.com", "hashedPassword", Role.BUYER);

        assertThat(user.getId()).isNotNull();
        assertThat(user.getEmail()).isEqualTo("user@test.com");
        assertThat(user.getPasswordHash()).isEqualTo("hashedPassword");
        assertThat(user.getRole()).isEqualTo(Role.BUYER);
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldGenerateUniqueIdForEachUser() {
        AuthUser user1 = AuthUser.create("a@test.com", "hash1", Role.BUYER);
        AuthUser user2 = AuthUser.create("b@test.com", "hash2", Role.BUYER);

        assertThat(user1.getId()).isNotEqualTo(user2.getId());
    }

    @Test
    void shouldCreateAdminUser() {
        AuthUser admin = AuthUser.create("admin@test.com", "hash", Role.ADMIN);

        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        assertThatThrownBy(() -> AuthUser.create(null, "hash", Role.BUYER))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("email");
    }

    @Test
    void shouldThrowWhenEmailIsBlank() {
        assertThatThrownBy(() -> AuthUser.create("   ", "hash", Role.BUYER))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("email");
    }

    @Test
    void shouldThrowWhenPasswordHashIsNull() {
        assertThatThrownBy(() -> AuthUser.create("user@test.com", null, Role.BUYER))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("passwordHash");
    }

    @Test
    void shouldThrowWhenPasswordHashIsBlank() {
        assertThatThrownBy(() -> AuthUser.create("user@test.com", "  ", Role.BUYER))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("passwordHash");
    }

    @Test
    void shouldThrowWhenRoleIsNull() {
        assertThatThrownBy(() -> AuthUser.create("user@test.com", "hash", null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("role");
    }

    @Test
    void createdAtAndUpdatedAtShouldBeEqualOnCreation() {
        AuthUser user = AuthUser.create("user@test.com", "hash", Role.BUYER);

        assertThat(user.getCreatedAt()).isEqualTo(user.getUpdatedAt());
    }
}
