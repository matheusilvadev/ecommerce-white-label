package com.ecommerce.notification.infrastructure.smtp;

import com.ecommerce.notification.application.port.EmailSenderPort;
import com.ecommerce.notification.infrastructure.config.NotificationProperties;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
// Ativo somente quando spring.mail.host for não-vazio.
// @ConditionalOnProperty considera "" como "property presente" → falso positivo;
// @ConditionalOnExpression checa o comprimento e ignora string vazia.
@ConditionalOnExpression("'${spring.mail.host:}'.length() > 0")
@RequiredArgsConstructor
public class SmtpEmailAdapter implements EmailSenderPort {

    private final JavaMailSender         mailSender;
    private final NotificationProperties properties;

    @Override
    public void send(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message, false, StandardCharsets.UTF_8.name());
            helper.setFrom(properties.fromEmail(), properties.fromName());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            mailSender.send(message);
        } catch (MessagingException | java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("Falha ao enviar e-mail para " + to, e);
        }
    }
}
