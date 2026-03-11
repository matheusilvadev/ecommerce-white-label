package com.ecommerce.user.application;

import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.event.EmailVerificationRequestedEvent;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.application.usecase.ResendVerificationEmailUseCase;
import com.ecommerce.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResendVerificationEmailUseCaseTest {

    @Mock UserRepository userRepository;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks ResendVerificationEmailUseCase resendVerificationEmailUseCase;

    private static final UUID USER_ID = UUID.randomUUID();

    private User unverifiedUser() {
        User user = User.createFromRegistration(USER_ID, "user@test.com");
        user.assignVerificationToken();
        return user;
    }

    @Test
    void shouldGenerateNewTokenForUnverifiedUser() {
        User user = unverifiedUser();
        String oldToken = user.getEmailVerificationToken();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        resendVerificationEmailUseCase.execute(USER_ID);

        assertThat(user.getEmailVerificationToken())
            .isNotBlank()
            .isNotEqualTo(oldToken);
    }

    @Test
    void shouldSaveUserWithNewToken() {
        User user = unverifiedUser();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        resendVerificationEmailUseCase.execute(USER_ID);

        verify(userRepository).save(user);
    }

    @Test
    void shouldPublishEmailVerificationRequestedEvent() {
        User user = unverifiedUser();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        resendVerificationEmailUseCase.execute(USER_ID);

        verify(eventPublisher).publishEvent(any(EmailVerificationRequestedEvent.class));
    }

    @Test
    void publishedEventShouldContainUpdatedToken() {
        User user = unverifiedUser();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        resendVerificationEmailUseCase.execute(USER_ID);

        ArgumentCaptor<EmailVerificationRequestedEvent> captor =
            ArgumentCaptor.forClass(EmailVerificationRequestedEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());

        assertThat(captor.getValue().token()).isEqualTo(user.getEmailVerificationToken());
        assertThat(captor.getValue().userId()).isEqualTo(USER_ID);
    }

    @Test
    void shouldThrowBusinessExceptionWhenAlreadyVerified() {
        User user = unverifiedUser();
        user.verifyEmail();
        when(userRepository.findById(USER_ID)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> resendVerificationEmailUseCase.execute(USER_ID))
            .isInstanceOf(BusinessException.class);

        verify(userRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldThrowNotFoundWhenUserDoesNotExist() {
        when(userRepository.findById(USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> resendVerificationEmailUseCase.execute(USER_ID))
            .isInstanceOf(NotFoundException.class);

        verify(userRepository, never()).save(any());
        verifyNoInteractions(eventPublisher);
    }
}
