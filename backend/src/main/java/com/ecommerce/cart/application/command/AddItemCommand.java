package com.ecommerce.cart.application.command;

import java.util.UUID;

public record AddItemCommand(UUID userId, UUID productId, int quantity) {}
