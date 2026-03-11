package com.ecommerce.payment.application.dto;

public record PaymentIntentResult(String stripePaymentIntentId, String clientSecret) {}
