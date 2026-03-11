package com.ecommerce.payment.application.event;

import java.util.UUID;

public record PaymentFailedEvent(UUID paymentId, UUID orderId, UUID userId) {}
