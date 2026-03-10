package com.ecommerce.auth.application;

import com.ecommerce.auth.application.command.LoginCommand;
import com.ecommerce.auth.application.port.AuthUserRepository;
import com.ecommerce.auth.application.port.JwtPort;
import com.ecommerce.auth.application.port.PasswordEncoderPort;
import com.ecommerce.auth.application.port.RefreshTokenRepository;
import com.ecommerce.auth.application.usecase.LoginUseCase;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.support.AuthUserTestFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock AuthUserRepository authUserRepository;
    @Mock PasswordEncoderPort passwordEncoder;
    @Mock JwtPort jwtPort;
    @Mock RefreshTokenRepository refreshTokenRepository;

    @InjectMocks LoginUseCase loginUseCase;

    @Test
    void shouldLoginSuccessfullyAndReturnTokens() {
        var command = new LoginCommand("user@test.com", "CorrectPass1!");
        var user = AuthUserTestFactory.valid();
        when(authUserRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("CorrectPass1!", user.getPasswordHash())).thenReturn(true);
        when(jwtPort.generateAccessToken(user)).thenReturn("access-token");

        var result = loginUseCase.execute(command);

        assertThat(result.accessToken()).isEqualTo("access-token");
        assertThat(result.refreshToken()).isNotBlank();
        verify(refreshTokenRepository).save(anyString(), any(), any());
    }

    @Test
    void shouldThrowUnauthorizedWhenEmailNotFound() {
        var command = new LoginCommand("unknown@test.com", "SomePass1!");
        when(authUserRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        var ex = catchThrowableOfType(() -> loginUseCase.execute(command), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(ex.getCode()).isEqualTo("INVALID_CREDENTIALS");
    }

    @Test
    void shouldThrowUnauthorizedWhenPasswordIsWrong() {
        var command = new LoginCommand("user@test.com", "WrongPass1!");
        var user = AuthUserTestFactory.valid();
        when(authUserRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPass1!", user.getPasswordHash())).thenReturn(false);

        var ex = catchThrowableOfType(() -> loginUseCase.execute(command), BusinessException.class);

        assertThat(ex).isNotNull();
        assertThat(ex.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(ex.getCode()).isEqualTo("INVALID_CREDENTIALS");
    }

    @Test
    void errorMessageMustBeIdenticalForNotFoundAndWrongPassword() {
        // Anti-enumeração: mensagem idêntica impede descoberta de emails cadastrados
        var commandNotFound = new LoginCommand("notfound@test.com", "Pass1!");
        var commandWrongPass = new LoginCommand("user@test.com", "WrongPass1!");
        var user = AuthUserTestFactory.valid();

        when(authUserRepository.findByEmail("notfound@test.com")).thenReturn(Optional.empty());
        when(authUserRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        var exNotFound = catchThrowableOfType(
            () -> loginUseCase.execute(commandNotFound), BusinessException.class);
        var exWrongPass = catchThrowableOfType(
            () -> loginUseCase.execute(commandWrongPass), BusinessException.class);

        assertThat(exNotFound.getMessage()).isEqualTo(exWrongPass.getMessage());
        assertThat(exNotFound.getCode()).isEqualTo(exWrongPass.getCode());
    }

    @Test
    void shouldNotSaveRefreshTokenOnFailedLogin() {
        var command = new LoginCommand("user@test.com", "WrongPass1!");
        var user = AuthUserTestFactory.valid();
        when(authUserRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        catchThrowable(() -> loginUseCase.execute(command));

        verify(refreshTokenRepository, never()).save(anyString(), any(), any());
    }

    @Test
    void shouldNotCallPasswordMatcherWhenEmailNotFound() {
        // Evita timing attack — não chamar BCrypt se email não existe
        var command = new LoginCommand("notfound@test.com", "Pass1!");
        when(authUserRepository.findByEmail("notfound@test.com")).thenReturn(Optional.empty());

        catchThrowable(() -> loginUseCase.execute(command));

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}
