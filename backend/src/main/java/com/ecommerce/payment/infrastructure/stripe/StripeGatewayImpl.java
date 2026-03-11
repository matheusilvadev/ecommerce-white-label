package com.ecommerce.payment.infrastructure.stripe;

import com.ecommerce.payment.application.dto.PaymentIntentResult;
import com.ecommerce.payment.application.dto.StripeWebhookEvent;
import com.ecommerce.payment.application.port.StripeGateway;
import com.ecommerce.shared.exception.BusinessException;
import com.stripe.Stripe;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Slf4j
@Component
class StripeGatewayImpl implements StripeGateway {

    @Value("${stripe.secret-key}")
    private String secretKey;

    @Value("${stripe.webhook-secret}")
    private String webhookSecret;

    @PostConstruct
    void init() {
        Stripe.apiKey = secretKey;
    }

    @Override
    @CircuitBreaker(name = "stripe", fallbackMethod = "createPaymentIntentFallback")
    public PaymentIntentResult createPaymentIntent(BigDecimal amount, String currency,
                                                    UUID orderId, UUID userId) {
        try {
            long amountInCents = amount.setScale(2, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .longValueExact();

            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(amountInCents)
                .setCurrency(currency.toLowerCase())
                .putMetadata("orderId", orderId.toString())
                .putMetadata("userId", userId.toString())
                .build();

            PaymentIntent intent = PaymentIntent.create(params);
            return new PaymentIntentResult(intent.getId(), intent.getClientSecret());

        } catch (StripeException e) {
            log.error("Erro ao criar PaymentIntent no Stripe", e);
            throw new RuntimeException("Falha na comunicação com o Stripe: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unused")
    private PaymentIntentResult createPaymentIntentFallback(BigDecimal amount, String currency,
                                                             UUID orderId, UUID userId,
                                                             Throwable t) {
        log.error("Circuit breaker Stripe aberto — createPaymentIntent falhou", t);
        throw new BusinessException("STRIPE_UNAVAILABLE",
            "Serviço de pagamento temporariamente indisponível. Tente novamente em instantes.",
            HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Override
    public StripeWebhookEvent parseWebhookEvent(String rawPayload, String stripeSignature) {
        try {
            Event event = Webhook.constructEvent(rawPayload, stripeSignature, webhookSecret);

            String paymentIntentId = extractPaymentIntentId(event);
            BigDecimal amount      = extractAmount(event);
            String currency        = extractCurrency(event);

            return new StripeWebhookEvent(event.getId(), event.getType(),
                paymentIntentId, amount, currency);

        } catch (SignatureVerificationException e) {
            log.warn("Webhook com assinatura inválida recebido", e);
            throw new BusinessException("INVALID_SIGNATURE",
                "Assinatura do webhook inválida", HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            log.error("Erro ao processar evento webhook do Stripe", e);
            throw new BusinessException("WEBHOOK_PARSE_ERROR",
                "Erro ao processar evento webhook", HttpStatus.BAD_REQUEST);
        }
    }

    private String extractPaymentIntentId(Event event) {
        return event.getDataObjectDeserializer()
            .getObject()
            .map(obj -> obj instanceof PaymentIntent pi ? pi.getId() : "")
            .orElse("");
    }

    private BigDecimal extractAmount(Event event) {
        return event.getDataObjectDeserializer()
            .getObject()
            .map(obj -> obj instanceof PaymentIntent pi
                ? BigDecimal.valueOf(pi.getAmount()).divide(BigDecimal.valueOf(100))
                : BigDecimal.ZERO)
            .orElse(BigDecimal.ZERO);
    }

    private String extractCurrency(Event event) {
        return event.getDataObjectDeserializer()
            .getObject()
            .map(obj -> obj instanceof PaymentIntent pi ? pi.getCurrency().toUpperCase() : "")
            .orElse("");
    }
}
