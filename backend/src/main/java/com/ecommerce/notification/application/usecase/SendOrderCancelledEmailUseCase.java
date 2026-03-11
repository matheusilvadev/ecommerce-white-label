package com.ecommerce.notification.application.usecase;

import com.ecommerce.notification.application.port.EmailSenderPort;
import com.ecommerce.notification.application.port.TemplateRendererPort;
import com.ecommerce.notification.application.port.UserEmailPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SendOrderCancelledEmailUseCase {

    private final UserEmailPort        userEmail;
    private final TemplateRendererPort templateRenderer;
    private final EmailSenderPort      emailSender;

    public void execute(UUID orderId, UUID userId) {
        String email = userEmail.getEmailByUserId(userId);
        Map<String, Object> vars = Map.of("orderId", orderId);
        String html = templateRenderer.render("notification/order-cancelled", vars);
        emailSender.send(email, "Pedido cancelado", html);
    }
}
