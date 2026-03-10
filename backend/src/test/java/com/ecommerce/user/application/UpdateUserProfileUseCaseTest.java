package com.ecommerce.user.application;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.command.UpdateUserProfileCommand;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.application.usecase.UpdateUserProfileUseCase;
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
class UpdateUserProfileUseCaseTest {

    @Mock UserRepository userRepository;
    @InjectMocks UpdateUserProfileUseCase updateUserProfileUseCase;

    @Test
    void shouldUpdateProfileSuccessfully() {
        UUID userId = UUID.randomUUID();
        User user = User.createFromRegistration(userId, "user@test.com");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new UpdateUserProfileCommand(userId, "João Silva", "+5511999999999");
        User result = updateUserProfileUseCase.execute(command);

        assertThat(result.getName()).isEqualTo("João Silva");
        assertThat(result.getPhone()).isEqualTo("+5511999999999");
        assertThat(result.getEmail()).isEqualTo("user@test.com");
    }

    @Test
    void shouldUpdateProfileWithNullPhone() {
        UUID userId = UUID.randomUUID();
        User user = User.createFromRegistration(userId, "user@test.com");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new UpdateUserProfileCommand(userId, "João Silva", null);
        User result = updateUserProfileUseCase.execute(command);

        assertThat(result.getName()).isEqualTo("João Silva");
        assertThat(result.getPhone()).isNull();
    }

    @Test
    void shouldPersistUpdatedUser() {
        UUID userId = UUID.randomUUID();
        User user = User.createFromRegistration(userId, "user@test.com");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var command = new UpdateUserProfileCommand(userId, "João Silva", null);
        updateUserProfileUseCase.execute(command);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowNotFoundWhenUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        var command = new UpdateUserProfileCommand(userId, "João Silva", null);

        assertThatThrownBy(() -> updateUserProfileUseCase.execute(command))
            .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldNotSaveWhenUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        var command = new UpdateUserProfileCommand(userId, "João Silva", null);

        assertThatThrownBy(() -> updateUserProfileUseCase.execute(command));
        verify(userRepository, never()).save(any());
    }
}
