package com.ecommerce.order.application.command;

import com.ecommerce.order.domain.ShippingAddress;

import java.util.UUID;

public record PlaceOrderCommand(UUID userId, ShippingAddress shippingAddress) {}
