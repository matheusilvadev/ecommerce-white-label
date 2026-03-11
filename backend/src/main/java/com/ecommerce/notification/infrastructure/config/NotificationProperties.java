package com.ecommerce.notification.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("notification")
public record NotificationProperties(
        String baseUrl,
        String fromEmail,
        String fromName) {
}
