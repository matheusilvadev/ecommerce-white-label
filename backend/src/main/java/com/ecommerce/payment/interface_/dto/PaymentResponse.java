package com.ecommerce.payment.interface_.dto;

import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(
    UUID          id,
    UUID          orderId,
    BigDecimal    amount,
    String        currency,
    String        clientSecret,
    PaymentStatus status,
    Instant       createdAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
            payment.getId(),
            payment.getOrderId(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getClientSecret(),
            payment.getStatus(),
            payment.getCreatedAt()
        );
    }
}
