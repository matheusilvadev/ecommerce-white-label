package com.ecommerce.notification.infrastructure.user;

import com.ecommerce.notification.application.port.UserEmailPort;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserEmailJdbcAdapter implements UserEmailPort {

    private final JdbcTemplate jdbc;

    @Override
    public String getEmailByUserId(UUID userId) {
        return jdbc.queryForObject(
                "SELECT email FROM users WHERE id = ?", String.class, userId);
    }
}
