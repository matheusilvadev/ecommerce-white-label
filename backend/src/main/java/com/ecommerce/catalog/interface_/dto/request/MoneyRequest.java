package com.ecommerce.catalog.interface_.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record MoneyRequest(
    @NotNull @DecimalMin(value = "0.00", message = "O valor deve ser maior ou igual a zero")
    BigDecimal amount,
    @NotBlank(message = "A moeda é obrigatória")
    String currency
) {}
