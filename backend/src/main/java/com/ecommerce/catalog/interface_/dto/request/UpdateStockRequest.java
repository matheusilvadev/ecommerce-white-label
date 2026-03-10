package com.ecommerce.catalog.interface_.dto.request;

import jakarta.validation.constraints.NotNull;

public record UpdateStockRequest(@NotNull(message = "O delta de estoque é obrigatório") Integer delta) {}
