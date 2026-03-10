package com.ecommerce.catalog.interface_.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record UpdateProductRequest(
    @NotBlank(message = "O nome do produto é obrigatório") String name,
    String description,
    @NotNull @Valid MoneyRequest price,
    @NotNull(message = "O ID da categoria é obrigatório") UUID categoryId
) {}
