package com.ecommerce.payment.application.port;

import com.ecommerce.payment.application.dto.OrderInfo;

import java.util.Optional;
import java.util.UUID;

public interface OrderPort {

    Optional<OrderInfo> findByIdAndUserId(UUID orderId, UUID userId);

    void markOrderAsPaid(UUID orderId);
}
