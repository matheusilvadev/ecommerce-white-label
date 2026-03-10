package com.ecommerce.user.application;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.application.usecase.GetUserProfileUseCase;
import com.ecommerce.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GetUserProfileUseCaseTest {

    @Mock UserRepository userRepository;
    @InjectMocks GetUserProfileUseCase getUserProfileUseCase;

    @Test
    void shouldReturnProfileWhenUserExists() {
        UUID userId = UUID.randomUUID();
        User user = User.createFromRegistration(userId, "user@test.com");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        User result = getUserProfileUseCase.execute(userId);

        assertThat(result.getId()).isEqualTo(userId);
        assertThat(result.getEmail()).isEqualTo("user@test.com");
    }

    @Test
    void shouldThrowNotFoundWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getUserProfileUseCase.execute(userId))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldQueryByExactUserId() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getUserProfileUseCase.execute(userId));

        verify(userRepository).findById(userId);
        verifyNoMoreInteractions(userRepository);
    }
}
