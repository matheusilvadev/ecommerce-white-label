package com.ecommerce.payment.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Payment {

    private final UUID          id;
    private final UUID          orderId;
    private final UUID          userId;
    private final BigDecimal    amount;
    private final String        currency;
    private final String        stripePaymentIntentId;
    private final String        clientSecret;
    private       PaymentStatus status;
    private final Instant       createdAt;
    private       Instant       updatedAt;

    private Payment(UUID id, UUID orderId, UUID userId, BigDecimal amount, String currency,
                    String stripePaymentIntentId, String clientSecret,
                    PaymentStatus status, Instant createdAt, Instant updatedAt) {
        this.id                    = id;
        this.orderId               = orderId;
        this.userId                = userId;
        this.amount                = amount;
        this.currency              = currency;
        this.stripePaymentIntentId = stripePaymentIntentId;
        this.clientSecret          = clientSecret;
        this.status                = status;
        this.createdAt             = createdAt;
        this.updatedAt             = updatedAt;
    }

    public static Payment create(UUID orderId, UUID userId, BigDecimal amount, String currency,
                                  String stripePaymentIntentId, String clientSecret) {
        if (orderId               == null)                          throw new IllegalArgumentException("orderId não pode ser nulo");
        if (userId                == null)                          throw new IllegalArgumentException("userId não pode ser nulo");
        if (amount                == null || amount.signum() < 0)   throw new IllegalArgumentException("amount inválido");
        if (stripePaymentIntentId == null || stripePaymentIntentId.isBlank()) throw new IllegalArgumentException("stripePaymentIntentId não pode ser vazio");
        if (clientSecret          == null || clientSecret.isBlank()) throw new IllegalArgumentException("clientSecret não pode ser vazio");

        Instant now = Instant.now();
        return new Payment(UUID.randomUUID(), orderId, userId, amount, currency,
            stripePaymentIntentId, clientSecret, PaymentStatus.PENDING, now, now);
    }

    public static Payment reconstitute(UUID id, UUID orderId, UUID userId, BigDecimal amount,
                                        String currency, String stripePaymentIntentId,
                                        String clientSecret, PaymentStatus status,
                                        Instant createdAt, Instant updatedAt) {
        return new Payment(id, orderId, userId, amount, currency,
            stripePaymentIntentId, clientSecret, status, createdAt, updatedAt);
    }

    // ── comportamento ─────────────────────────────────────────────────────────

    public void markSucceeded() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Apenas pagamentos PENDING podem ser marcados como SUCCEEDED. Status atual: " + this.status);
        }
        this.status    = PaymentStatus.SUCCEEDED;
        this.updatedAt = Instant.now();
    }

    public void markFailed() {
        if (this.status != PaymentStatus.PENDING) {
            throw new IllegalStateException("Apenas pagamentos PENDING podem ser marcados como FAILED. Status atual: " + this.status);
        }
        this.status    = PaymentStatus.FAILED;
        this.updatedAt = Instant.now();
    }

    // ── getters ───────────────────────────────────────────────────────────────

    public UUID          getId()                    { return id; }
    public UUID          getOrderId()               { return orderId; }
    public UUID          getUserId()                { return userId; }
    public BigDecimal    getAmount()                { return amount; }
    public String        getCurrency()              { return currency; }
    public String        getStripePaymentIntentId() { return stripePaymentIntentId; }
    public String        getClientSecret()          { return clientSecret; }
    public PaymentStatus getStatus()               { return status; }
    public Instant       getCreatedAt()             { return createdAt; }
    public Instant       getUpdatedAt()             { return updatedAt; }
}
