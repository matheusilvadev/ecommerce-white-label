package com.ecommerce.auth.domain.event;

import com.ecommerce.shared.event.DomainEvent;

import java.util.UUID;

public class UserRegisteredEvent extends DomainEvent {

    private final UUID userId;
    private final String email;

    public UserRegisteredEvent(UUID userId, String email) {
        super();
        this.userId = userId;
        this.email = email;
    }

    public UUID getUserId() { return userId; }
    public String getEmail() { return email; }
}
