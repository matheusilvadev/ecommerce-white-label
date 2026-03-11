package com.ecommerce.user.application.port;

import com.ecommerce.user.domain.User;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    Optional<User> findByEmailVerificationToken(String token);
}
