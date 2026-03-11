package com.ecommerce.payment.application.dto;

import com.ecommerce.order.domain.OrderStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderInfo(
    UUID        orderId,
    UUID        userId,
    BigDecimal  total,
    String      currency,
    OrderStatus status
) {}
