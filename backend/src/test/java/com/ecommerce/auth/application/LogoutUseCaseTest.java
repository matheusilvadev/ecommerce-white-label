package com.ecommerce.auth.application;

import com.ecommerce.auth.application.port.RefreshTokenRepository;
import com.ecommerce.auth.application.usecase.LogoutUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogoutUseCaseTest {

    @Mock RefreshTokenRepository refreshTokenRepository;

    @InjectMocks LogoutUseCase logoutUseCase;

    @Test
    void shouldDeleteRefreshTokenOnLogout() {
        logoutUseCase.execute("some-refresh-token");

        verify(refreshTokenRepository).deleteByToken("some-refresh-token");
    }

    @Test
    void shouldNotThrowWhenTokenDoesNotExist() {
        // Logout é idempotente — token já expirado ou inexistente não é erro
        doNothing().when(refreshTokenRepository).deleteByToken(anyString());

        assertThatCode(() -> logoutUseCase.execute("non-existent-token"))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldDelegateExactTokenToRepository() {
        var specificToken = "token-abc-123-xyz";

        logoutUseCase.execute(specificToken);

        verify(refreshTokenRepository).deleteByToken(specificToken);
        verifyNoMoreInteractions(refreshTokenRepository);
    }
}
