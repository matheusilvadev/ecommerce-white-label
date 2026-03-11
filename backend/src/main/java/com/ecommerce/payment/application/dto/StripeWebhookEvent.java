package com.ecommerce.payment.application.dto;

import java.math.BigDecimal;

public record StripeWebhookEvent(
    String     eventId,
    String     type,
    String     paymentIntentId,
    BigDecimal amountReceived,
    String     currency
) {}
