package com.ecommerce.catalog.interface_.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateCategoryRequest(@NotBlank(message = "O nome da categoria é obrigatório") String name) {}
