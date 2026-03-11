package com.ecommerce.payment.application.event;

import java.util.UUID;

public record PaymentSucceededEvent(UUID paymentId, UUID orderId, UUID userId) {}
