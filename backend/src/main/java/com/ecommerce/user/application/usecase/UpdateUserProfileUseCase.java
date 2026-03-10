package com.ecommerce.user.application.usecase;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.command.UpdateUserProfileCommand;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateUserProfileUseCase {

    private final UserRepository userRepository;

    @Transactional
    public User execute(UpdateUserProfileCommand command) {
        User user = userRepository.findById(command.userId())
            .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        user.updateProfile(command.name(), command.phone());
        return userRepository.save(user);
    }
}
