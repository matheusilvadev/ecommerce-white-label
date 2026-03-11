package com.ecommerce.user.application;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.application.usecase.VerifyEmailUseCase;
import com.ecommerce.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VerifyEmailUseCaseTest {

    @Mock UserRepository userRepository;
    @InjectMocks VerifyEmailUseCase verifyEmailUseCase;

    private User unverifiedUserWithToken() {
        User user = User.createFromRegistration(UUID.randomUUID(), "user@test.com");
        user.assignVerificationToken();
        return user;
    }

    @Test
    void shouldVerifyEmailWithValidToken() {
        User user = unverifiedUserWithToken();
        String token = user.getEmailVerificationToken();
        when(userRepository.findByEmailVerificationToken(token)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        verifyEmailUseCase.execute(token);

        assertThat(user.isEmailVerified()).isTrue();
    }

    @Test
    void shouldClearTokenAfterVerification() {
        User user = unverifiedUserWithToken();
        String token = user.getEmailVerificationToken();
        when(userRepository.findByEmailVerificationToken(token)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        verifyEmailUseCase.execute(token);

        assertThat(user.getEmailVerificationToken()).isNull();
    }

    @Test
    void shouldSaveUserAfterVerification() {
        User user = unverifiedUserWithToken();
        String token = user.getEmailVerificationToken();
        when(userRepository.findByEmailVerificationToken(token)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        verifyEmailUseCase.execute(token);

        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowNotFoundForUnknownToken() {
        when(userRepository.findByEmailVerificationToken("token-invalido"))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> verifyEmailUseCase.execute("token-invalido"))
            .isInstanceOf(NotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenTokenIsNull() {
        assertThatThrownBy(() -> verifyEmailUseCase.execute(null))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldThrowWhenTokenIsBlank() {
        assertThatThrownBy(() -> verifyEmailUseCase.execute("   "))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(userRepository);
    }
}
