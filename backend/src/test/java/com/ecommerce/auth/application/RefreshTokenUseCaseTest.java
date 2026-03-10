package com.ecommerce.auth.application;

import com.ecommerce.auth.application.command.RefreshTokenCommand;
import com.ecommerce.auth.application.port.AuthUserRepository;
import com.ecommerce.auth.application.port.JwtPort;
import com.ecommerce.auth.application.port.RefreshTokenRepository;
import com.ecommerce.auth.application.usecase.RefreshTokenUseCase;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.support.AuthUserTestFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefreshTokenUseCaseTest {

    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock AuthUserRepository authUserRepository;
    @Mock JwtPort jwtPort;

    @InjectMocks RefreshTokenUseCase refreshTokenUseCase;

    @Test
    void shouldReturnNewAccessTokenForValidRefreshToken() {
        var user = AuthUserTestFactory.valid();
        var command = new RefreshTokenCommand("valid-refresh-token");
        when(refreshTokenRepository.findUserIdByToken("valid-refresh-token"))
            .thenReturn(Optional.of(user.getId()));
        when(authUserRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(jwtPort.generateAccessToken(user)).thenReturn("new-access-token");

        var result = refreshTokenUseCase.execute(command);

        assertThat(result.accessToken()).isEqualTo("new-access-token");
    }

    @Test
    void shouldRotateRefreshTokenOnRefresh() {
        // Refresh token rotation: o token antigo é invalidado e um novo é gerado
        var user = AuthUserTestFactory.valid();
        var command = new RefreshTokenCommand("old-refresh-token");
        when(refreshTokenRepository.findUserIdByToken("old-refresh-token"))
            .thenReturn(Optional.of(user.getId()));
        when(authUserRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(jwtPort.generateAccessToken(user)).thenReturn("new-access-token");

        var result = refreshTokenUseCase.execute(command);

        verify(refreshTokenRepository).deleteByToken("old-refresh-token");
        verify(refreshTokenRepository).save(anyString(), any(), any());
        assertThat(result.refreshToken())
            .isNotBlank()
            .isNotEqualTo("old-refresh-token");
    }

    @Test
    void shouldThrowWhenRefreshTokenNotFound() {
        var command = new RefreshTokenCommand("unknown-token");
        when(refreshTokenRepository.findUserIdByToken("unknown-token"))
            .thenReturn(Optional.empty());

        var ex = catchThrowableOfType(
            () -> refreshTokenUseCase.execute(command), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getCode()).isEqualTo("INVALID_REFRESH_TOKEN");
    }

    @Test
    void shouldThrowWhenUserAssociatedWithTokenNoLongerExists() {
        var orphanUserId = UUID.randomUUID();
        var command = new RefreshTokenCommand("orphan-token");
        when(refreshTokenRepository.findUserIdByToken("orphan-token"))
            .thenReturn(Optional.of(orphanUserId));
        when(authUserRepository.findById(orphanUserId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> refreshTokenUseCase.execute(command))
            .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldNotRotateTokenWhenUserNotFound() {
        var orphanUserId = UUID.randomUUID();
        var command = new RefreshTokenCommand("orphan-token");
        when(refreshTokenRepository.findUserIdByToken("orphan-token"))
            .thenReturn(Optional.of(orphanUserId));
        when(authUserRepository.findById(orphanUserId)).thenReturn(Optional.empty());

        catchThrowable(() -> refreshTokenUseCase.execute(command));

        verify(refreshTokenRepository, never()).save(anyString(), any(), any());
        verify(refreshTokenRepository, never()).deleteByToken(anyString());
    }
}
