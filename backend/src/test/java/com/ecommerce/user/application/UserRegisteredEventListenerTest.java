package com.ecommerce.user.application;

import com.ecommerce.auth.domain.event.UserRegisteredEvent;
import com.ecommerce.user.application.event.EmailVerificationRequestedEvent;
import com.ecommerce.user.application.listener.UserRegisteredEventListener;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRegisteredEventListenerTest {

    @Mock UserRepository userRepository;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks UserRegisteredEventListener listener;

    private static final UUID   USER_ID = UUID.randomUUID();
    private static final String EMAIL   = "user@test.com";

    private UserRegisteredEvent event() {
        return new UserRegisteredEvent(USER_ID, EMAIL);
    }

    @Test
    void shouldSaveUserWithEmailVerifiedFalse() {
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        listener.onUserRegistered(event());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().isEmailVerified()).isFalse();
    }

    @Test
    void shouldSaveUserWithNonNullVerificationToken() {
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        listener.onUserRegistered(event());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmailVerificationToken()).isNotBlank();
    }

    @Test
    void shouldPublishEmailVerificationRequestedEvent() {
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        listener.onUserRegistered(event());

        verify(eventPublisher).publishEvent(any(EmailVerificationRequestedEvent.class));
    }

    @Test
    void publishedEventShouldContainCorrectEmailAndToken() {
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        listener.onUserRegistered(event());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        String savedToken = userCaptor.getValue().getEmailVerificationToken();

        ArgumentCaptor<EmailVerificationRequestedEvent> eventCaptor =
            ArgumentCaptor.forClass(EmailVerificationRequestedEvent.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());

        EmailVerificationRequestedEvent published = eventCaptor.getValue();
        assertThat(published.email()).isEqualTo(EMAIL);
        assertThat(published.token()).isEqualTo(savedToken);
        assertThat(published.userId()).isEqualTo(USER_ID);
    }
}
