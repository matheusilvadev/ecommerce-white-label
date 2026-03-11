package com.ecommerce.support;

import com.ecommerce.notification.application.port.EmailSenderPort;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Fornece um EmailSenderPort no-op para testes de integração.
 * Ativado automaticamente quando nenhum EmailSenderPort real está presente
 * (i.e., quando spring.mail.host não está configurado).
 */
@TestConfiguration
public class NoopEmailConfig {

    @Bean
    @ConditionalOnMissingBean(EmailSenderPort.class)
    EmailSenderPort noopEmailSender() {
        return (to, subject, htmlBody) -> { /* no-op */ };
    }
}
