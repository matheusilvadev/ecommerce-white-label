package com.ecommerce.notification.application.port;

import java.util.UUID;

public interface UserEmailPort {
    String getEmailByUserId(UUID userId);
}
