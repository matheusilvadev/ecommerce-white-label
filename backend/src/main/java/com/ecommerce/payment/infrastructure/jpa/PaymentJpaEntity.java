package com.ecommerce.payment.infrastructure.jpa;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class PaymentJpaEntity {

    @Id
    private UUID id;

    @Column(name = "order_id", nullable = false, unique = true)
    private UUID orderId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(name = "stripe_payment_intent_id", nullable = false, unique = true, length = 100)
    private String stripePaymentIntentId;

    @Column(name = "client_secret", nullable = false, length = 500)
    private String clientSecret;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    static PaymentJpaEntity fromDomain(Payment payment) {
        var entity                    = new PaymentJpaEntity();
        entity.id                    = payment.getId();
        entity.orderId               = payment.getOrderId();
        entity.userId                = payment.getUserId();
        entity.amount                = payment.getAmount();
        entity.currency              = payment.getCurrency();
        entity.stripePaymentIntentId = payment.getStripePaymentIntentId();
        entity.clientSecret          = payment.getClientSecret();
        entity.status                = payment.getStatus();
        entity.createdAt             = payment.getCreatedAt();
        entity.updatedAt             = payment.getUpdatedAt();
        return entity;
    }

    Payment toDomain() {
        return Payment.reconstitute(id, orderId, userId, amount, currency,
            stripePaymentIntentId, clientSecret, status, createdAt, updatedAt);
    }
}
