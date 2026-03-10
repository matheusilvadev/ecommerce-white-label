package com.ecommerce.auth.application.usecase;

import com.ecommerce.auth.application.TokenConstants;
import com.ecommerce.auth.application.command.RefreshTokenCommand;
import com.ecommerce.auth.application.dto.TokenResult;
import com.ecommerce.auth.application.port.AuthUserRepository;
import com.ecommerce.auth.application.port.JwtPort;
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
public class RefreshTokenUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthUserRepository authUserRepository;
    private final JwtPort jwtPort;

    @Transactional
    public TokenResult execute(RefreshTokenCommand command) {
        UUID userId = refreshTokenRepository.findUserIdByToken(command.token())
            .orElseThrow(() -> new BusinessException(
                "INVALID_REFRESH_TOKEN", "Refresh token inválido", HttpStatus.UNAUTHORIZED));

        AuthUser user = authUserRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(
                "INVALID_REFRESH_TOKEN", "Refresh token inválido", HttpStatus.UNAUTHORIZED));

        // Rotação do refresh token: invalida o antigo, gera novo
        refreshTokenRepository.deleteByToken(command.token());
        String newRefreshToken = issueNewRefreshToken(userId);
        String accessToken     = jwtPort.generateAccessToken(user);

        return new TokenResult(accessToken, newRefreshToken);
    }

    private String issueNewRefreshToken(UUID userId) {
        String token    = UUID.randomUUID().toString();
        Instant expires = Instant.now().plus(TokenConstants.REFRESH_TOKEN_DURATION);
        refreshTokenRepository.save(token, userId, expires);
        return token;
    }
}
