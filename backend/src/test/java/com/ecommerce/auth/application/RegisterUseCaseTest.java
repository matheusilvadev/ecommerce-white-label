package com.ecommerce.auth.application;

import com.ecommerce.auth.application.command.RegisterCommand;
import com.ecommerce.auth.application.port.AuthUserRepository;
import com.ecommerce.auth.application.port.JwtPort;
import com.ecommerce.auth.application.port.PasswordEncoderPort;
import com.ecommerce.auth.application.port.RefreshTokenRepository;
import com.ecommerce.auth.application.usecase.RegisterUseCase;
import com.ecommerce.auth.domain.AuthUser;
import com.ecommerce.auth.domain.Role;
import com.ecommerce.auth.domain.event.UserRegisteredEvent;
import com.ecommerce.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RegisterUseCaseTest {

    @Mock AuthUserRepository authUserRepository;
    @Mock PasswordEncoderPort passwordEncoder;
    @Mock JwtPort jwtPort;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock ApplicationEventPublisher eventPublisher;

    @InjectMocks RegisterUseCase registerUseCase;

    @Test
    void shouldRegisterSuccessfullyAndReturnTokens() {
        var command = new RegisterCommand("user@test.com", "StrongPass1!");
        when(authUserRepository.existsByEmail("user@test.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass1!")).thenReturn("hashed");
        when(authUserRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(jwtPort.generateAccessToken(any())).thenReturn("access-token");

        var result = registerUseCase.execute(command);

        assertThat(result.accessToken()).isEqualTo("access-token");
        assertThat(result.refreshToken()).isNotBlank();
    }

    @Test
    void shouldAlwaysAssignBuyerRoleOnSelfRegistration() {
        var command = new RegisterCommand("user@test.com", "StrongPass1!");
        when(authUserRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(authUserRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(jwtPort.generateAccessToken(any())).thenReturn("token");

        registerUseCase.execute(command);

        var captor = ArgumentCaptor.forClass(AuthUser.class);
        verify(authUserRepository).save(captor.capture());
        assertThat(captor.getValue().getRole()).isEqualTo(Role.BUYER);
    }

    @Test
    void shouldPersistEncodedPasswordAndNotRawPassword() {
        var command = new RegisterCommand("user@test.com", "PlainPassword1!");
        when(authUserRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("PlainPassword1!")).thenReturn("bcrypt-hash");
        when(authUserRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(jwtPort.generateAccessToken(any())).thenReturn("token");

        registerUseCase.execute(command);

        var captor = ArgumentCaptor.forClass(AuthUser.class);
        verify(authUserRepository).save(captor.capture());
        assertThat(captor.getValue().getPasswordHash())
            .isEqualTo("bcrypt-hash")
            .doesNotContain("PlainPassword1!");
    }

    @Test
    void shouldPublishUserRegisteredEventAfterSuccessfulRegistration() {
        var command = new RegisterCommand("user@test.com", "StrongPass1!");
        when(authUserRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(authUserRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(jwtPort.generateAccessToken(any())).thenReturn("token");

        registerUseCase.execute(command);

        var captor = ArgumentCaptor.forClass(UserRegisteredEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("user@test.com");
        assertThat(captor.getValue().getUserId()).isNotNull();
    }

    @Test
    void shouldSaveRefreshTokenAfterSuccessfulRegistration() {
        var command = new RegisterCommand("user@test.com", "StrongPass1!");
        when(authUserRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed");
        when(authUserRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(jwtPort.generateAccessToken(any())).thenReturn("token");

        registerUseCase.execute(command);

        verify(refreshTokenRepository).save(anyString(), any(), any(Instant.class));
    }

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        var command = new RegisterCommand("existing@test.com", "StrongPass1!");
        when(authUserRepository.existsByEmail("existing@test.com")).thenReturn(true);

        assertThatThrownBy(() -> registerUseCase.execute(command))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("Email já cadastrado");

        verify(authUserRepository, never()).save(any());
        verify(eventPublisher, never()).publishEvent(any());
        verify(refreshTokenRepository, never()).save(anyString(), any(), any());
    }

    @Test
    void shouldThrowWithCorrectErrorCodeWhenEmailAlreadyExists() {
        var command = new RegisterCommand("existing@test.com", "StrongPass1!");
        when(authUserRepository.existsByEmail("existing@test.com")).thenReturn(true);

        var ex = catchThrowableOfType(() -> registerUseCase.execute(command), BusinessException.class);

        assertThat(ex.getCode()).isEqualTo("EMAIL_ALREADY_EXISTS");
    }
}
