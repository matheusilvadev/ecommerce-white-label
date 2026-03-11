package com.ecommerce.order.interface_.dto;

import com.ecommerce.order.domain.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}
