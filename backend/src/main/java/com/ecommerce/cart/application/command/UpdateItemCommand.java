package com.ecommerce.cart.application.command;

import java.util.UUID;

public record UpdateItemCommand(UUID userId, UUID productId, int quantity) {}
