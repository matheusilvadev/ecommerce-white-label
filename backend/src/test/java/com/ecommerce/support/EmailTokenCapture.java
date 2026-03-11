package com.ecommerce.support;

import com.ecommerce.user.application.event.EmailVerificationRequestedEvent;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.event.EventListener;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Captura EmailVerificationRequestedEvent em testes de integração.
 * Simula o que o módulo notification fará em produção.
 */
@TestConfiguration
public class EmailTokenCapture {

    private final ConcurrentHashMap<String, String> tokensByEmail = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, String> tokensByUserId  = new ConcurrentHashMap<>();

    @EventListener
    public void onEmailVerificationRequested(EmailVerificationRequestedEvent event) {
        tokensByEmail.put(event.email(), event.token());
        tokensByUserId.put(event.userId(), event.token());
    }

    public String getTokenForEmail(String email) {
        return tokensByEmail.get(email);
    }

    public String getTokenForUser(UUID userId) {
        return tokensByUserId.get(userId);
    }
}
