package com.ecommerce.auth.application.port;

import com.ecommerce.auth.domain.AuthUser;

import java.util.Optional;
import java.util.UUID;

public interface AuthUserRepository {
    AuthUser save(AuthUser user);
    Optional<AuthUser> findByEmail(String email);
    Optional<AuthUser> findById(UUID id);
    boolean existsByEmail(String email);
}
