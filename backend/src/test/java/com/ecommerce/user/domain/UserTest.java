package com.ecommerce.user.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Testa os invariantes da entidade de domínio User.
 * Zero dependências de framework — JUnit puro.
 */
class UserTest {

    @Test
    void shouldCreateFromRegistrationWithIdAndEmail() {
        UUID id = UUID.randomUUID();

        User user = User.createFromRegistration(id, "user@test.com");

        assertThat(user.getId()).isEqualTo(id);
        assertThat(user.getEmail()).isEqualTo("user@test.com");
        assertThat(user.getName()).isNull();
        assertThat(user.getPhone()).isNull();
        assertThat(user.getCreatedAt()).isNotNull();
        assertThat(user.getUpdatedAt()).isNotNull();
    }

    @Test
    void createdAtAndUpdatedAtShouldBeEqualOnCreation() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");

        assertThat(user.getCreatedAt()).isEqualTo(user.getUpdatedAt());
    }

    @Test
    void shouldThrowWhenIdIsNull() {
        assertThatThrownBy(() -> User.createFromRegistration(null, "user@test.com"))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenEmailIsNull() {
        assertThatThrownBy(() -> User.createFromRegistration(UUID.randomUUID(), null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("email");
    }

    @Test
    void shouldThrowWhenEmailIsBlank() {
        assertThatThrownBy(() -> User.createFromRegistration(UUID.randomUUID(), "   "))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("email");
    }

    @Test
    void shouldUpdateProfileWithNameAndPhone() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");

        user.updateProfile("João Silva", "+5511999999999");

        assertThat(user.getName()).isEqualTo("João Silva");
        assertThat(user.getPhone()).isEqualTo("+5511999999999");
    }

    @Test
    void shouldUpdateProfileWithNameOnlyPhoneRemainsNull() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");

        user.updateProfile("João Silva", null);

        assertThat(user.getName()).isEqualTo("João Silva");
        assertThat(user.getPhone()).isNull();
    }

    @Test
    void shouldThrowWhenNameIsNullOnUpdate() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");

        assertThatThrownBy(() -> user.updateProfile(null, "+5511999999999"))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("nome");
    }

    @Test
    void shouldThrowWhenNameIsBlankOnUpdate() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");

        assertThatThrownBy(() -> user.updateProfile("   ", null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("nome");
    }

    @Test
    void createdAtShouldNotChangeAfterUpdate() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");
        Instant createdAt = user.getCreatedAt();

        user.updateProfile("João Silva", null);

        assertThat(user.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void updatedAtShouldBeAfterOrEqualToCreatedAtAfterUpdate() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");
        Instant createdAt = user.getCreatedAt();

        user.updateProfile("João Silva", null);

        assertThat(user.getUpdatedAt()).isAfterOrEqualTo(createdAt);
    }
}
