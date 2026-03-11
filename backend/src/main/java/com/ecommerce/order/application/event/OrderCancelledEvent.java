package com.ecommerce.order.application.event;

import java.util.UUID;

public record OrderCancelledEvent(UUID orderId, UUID userId) {}
