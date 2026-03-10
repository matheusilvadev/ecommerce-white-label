package com.ecommerce.catalog.application.command;

import com.ecommerce.catalog.domain.Money;

import java.util.UUID;

public record CreateProductCommand(
    String name,
    String description,
    Money  price,
    UUID   categoryId
) {}
