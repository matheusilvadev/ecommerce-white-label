package com.ecommerce.order.application.command;

import com.ecommerce.order.domain.OrderStatus;

import java.util.UUID;

public record UpdateOrderStatusCommand(UUID orderId, OrderStatus newStatus) {}
