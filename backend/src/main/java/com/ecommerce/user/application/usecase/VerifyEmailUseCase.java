package com.ecommerce.user.application.usecase;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class VerifyEmailUseCase {

    private final UserRepository userRepository;

    @Transactional
    public void execute(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token de verificação não pode ser nulo ou vazio");
        }

        User user = userRepository.findByEmailVerificationToken(token)
            .orElseThrow(() -> new NotFoundException("Token de verificação inválido ou já utilizado"));

        user.verifyEmail();
        userRepository.save(user);
    }
}
