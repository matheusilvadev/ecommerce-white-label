package com.ecommerce.payment.application.port;

import com.ecommerce.payment.application.dto.PaymentIntentResult;
import com.ecommerce.payment.application.dto.StripeWebhookEvent;

import java.math.BigDecimal;
import java.util.UUID;

public interface StripeGateway {

    PaymentIntentResult createPaymentIntent(BigDecimal amount, String currency,
                                             UUID orderId, UUID userId);

    StripeWebhookEvent parseWebhookEvent(String rawPayload, String stripeSignature);
}
