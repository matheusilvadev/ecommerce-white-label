package com.ecommerce.auth.application.usecase;

import com.ecommerce.auth.application.TokenConstants;
import com.ecommerce.auth.application.command.LoginCommand;
import com.ecommerce.auth.application.dto.TokenResult;
import com.ecommerce.auth.application.port.AuthUserRepository;
import com.ecommerce.auth.application.port.JwtPort;
import com.ecommerce.auth.application.port.PasswordEncoderPort;
import com.ecommerce.auth.application.port.RefreshTokenRepository;
import com.ecommerce.auth.domain.AuthUser;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoginUseCase {

    // Mensagem genérica — previne enumeração de emails cadastrados
    private static final String INVALID_MSG = "Email ou senha inválidos";

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final JwtPort jwtPort;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional
    public TokenResult execute(LoginCommand command) {
        AuthUser user = authUserRepository.findByEmail(command.email())
            .orElseThrow(() -> invalidCredentials());

        if (!passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }

        String refreshToken = generateAndSaveRefreshToken(user.getId());
        String accessToken  = jwtPort.generateAccessToken(user);

        return new TokenResult(accessToken, refreshToken);
    }

    private BusinessException invalidCredentials() {
        return new BusinessException("INVALID_CREDENTIALS", INVALID_MSG, HttpStatus.UNAUTHORIZED);
    }

    private String generateAndSaveRefreshToken(UUID userId) {
        String token    = UUID.randomUUID().toString();
        Instant expires = Instant.now().plus(TokenConstants.REFRESH_TOKEN_DURATION);
        refreshTokenRepository.save(token, userId, expires);
        return token;
    }
}
