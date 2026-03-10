package com.ecommerce.auth.infrastructure.persistence;

import com.ecommerce.auth.application.port.AuthUserRepository;
import com.ecommerce.auth.domain.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AuthUserRepositoryAdapter implements AuthUserRepository {

    private final AuthUserJpaRepository jpaRepository;

    @Override
    public AuthUser save(AuthUser user) {
        return jpaRepository.save(AuthUserJpaEntity.fromDomain(user)).toDomain();
    }

    @Override
    public Optional<AuthUser> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(AuthUserJpaEntity::toDomain);
    }

    @Override
    public Optional<AuthUser> findById(UUID id) {
        return jpaRepository.findById(id).map(AuthUserJpaEntity::toDomain);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }
}
