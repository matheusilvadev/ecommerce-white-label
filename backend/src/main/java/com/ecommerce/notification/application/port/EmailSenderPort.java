package com.ecommerce.notification.application.port;

public interface EmailSenderPort {
    void send(String to, String subject, String htmlBody);
}
