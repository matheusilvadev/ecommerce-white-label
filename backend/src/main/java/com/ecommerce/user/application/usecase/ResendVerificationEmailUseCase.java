package com.ecommerce.user.application.usecase;

import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.user.application.event.EmailVerificationRequestedEvent;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ResendVerificationEmailUseCase {

    private final UserRepository        userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void execute(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new NotFoundException("Usuário não encontrado"));

        if (user.isEmailVerified()) {
            throw new BusinessException("EMAIL_ALREADY_VERIFIED",
                "O e-mail deste usuário já foi verificado");
        }

        user.assignVerificationToken();
        userRepository.save(user);
        eventPublisher.publishEvent(new EmailVerificationRequestedEvent(
            user.getId(), user.getEmail(), user.getEmailVerificationToken()));
    }
}
