package com.ecommerce.notification.application.usecase;

import com.ecommerce.notification.application.port.EmailSenderPort;
import com.ecommerce.notification.application.port.TemplateRendererPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SendVerificationEmailUseCase {

    private final TemplateRendererPort templateRenderer;
    private final EmailSenderPort      emailSender;
    private final String               baseUrl;

    public SendVerificationEmailUseCase(TemplateRendererPort templateRenderer,
                                        EmailSenderPort emailSender,
                                        @Value("${notification.base-url}") String baseUrl) {
        this.templateRenderer = templateRenderer;
        this.emailSender      = emailSender;
        this.baseUrl          = baseUrl;
    }

    public void execute(String email, String token) {
        String verificationUrl = baseUrl + "/verify-email?token=" + token;
        Map<String, Object> vars = Map.of("token", token, "verificationUrl", verificationUrl);
        String html = templateRenderer.render("notification/verification-email", vars);
        emailSender.send(email, "Verifique seu e-mail", html);
    }
}
