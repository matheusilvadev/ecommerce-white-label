package com.ecommerce.auth.application.usecase;

import com.ecommerce.auth.application.TokenConstants;
import com.ecommerce.auth.application.command.RegisterCommand;
import com.ecommerce.auth.application.dto.TokenResult;
import com.ecommerce.auth.application.port.AuthUserRepository;
import com.ecommerce.auth.application.port.JwtPort;
import com.ecommerce.auth.application.port.PasswordEncoderPort;
import com.ecommerce.auth.application.port.RefreshTokenRepository;
import com.ecommerce.auth.domain.AuthUser;
import com.ecommerce.auth.domain.Role;
import com.ecommerce.auth.domain.event.UserRegisteredEvent;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RegisterUseCase {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final JwtPort jwtPort;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public TokenResult execute(RegisterCommand command) {
        if (authUserRepository.existsByEmail(command.email())) {
            throw new BusinessException("EMAIL_ALREADY_EXISTS", "Email já cadastrado");
        }

        String passwordHash = passwordEncoder.encode(command.password());
        AuthUser user = authUserRepository.save(
            AuthUser.create(command.email(), passwordHash, Role.BUYER)
        );

        String refreshToken = generateAndSaveRefreshToken(user.getId());
        String accessToken  = jwtPort.generateAccessToken(user);

        eventPublisher.publishEvent(new UserRegisteredEvent(user.getId(), user.getEmail()));

        return new TokenResult(accessToken, refreshToken);
    }

    private String generateAndSaveRefreshToken(UUID userId) {
        String token    = UUID.randomUUID().toString();
        Instant expires = Instant.now().plus(TokenConstants.REFRESH_TOKEN_DURATION);
        refreshTokenRepository.save(token, userId, expires);
        return token;
    }
}
