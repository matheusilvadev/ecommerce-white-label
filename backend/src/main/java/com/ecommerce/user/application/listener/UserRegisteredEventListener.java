package com.ecommerce.user.application.listener;

import com.ecommerce.auth.domain.event.UserRegisteredEvent;
import com.ecommerce.user.application.event.EmailVerificationRequestedEvent;
import com.ecommerce.user.application.port.UserRepository;
import com.ecommerce.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserRegisteredEventListener {

    private final UserRepository        userRepository;
    private final ApplicationEventPublisher eventPublisher;

    @EventListener
    public void onUserRegistered(UserRegisteredEvent event) {
        User profile = User.createFromRegistration(event.getUserId(), event.getEmail());
        profile.assignVerificationToken();
        userRepository.save(profile);
        eventPublisher.publishEvent(new EmailVerificationRequestedEvent(
            profile.getId(), profile.getEmail(), profile.getEmailVerificationToken()));
    }
}
