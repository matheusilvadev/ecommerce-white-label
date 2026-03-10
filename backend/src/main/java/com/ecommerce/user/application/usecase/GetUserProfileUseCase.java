package com.ecommerce.user.application.usecase;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetUserProfileUseCase {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public User execute(UUID userId) {
        return userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));
    }
}
