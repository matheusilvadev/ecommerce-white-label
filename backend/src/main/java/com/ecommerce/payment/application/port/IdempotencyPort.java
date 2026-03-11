package com.ecommerce.payment.application.port;

public interface IdempotencyPort {

    boolean isAlreadyProcessed(String eventId);

    void markAsProcessed(String eventId);
}
