package com.ecommerce.order.application.event;

import java.util.UUID;

public record OrderPlacedEvent(UUID orderId, UUID userId) {}
