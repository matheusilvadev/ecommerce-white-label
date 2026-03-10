package com.ecommerce.catalog.application.command;

import com.ecommerce.catalog.domain.Money;

import java.util.UUID;

public record UpdateProductCommand(
    UUID   id,
    String name,
    String description,
    Money  price,
    UUID   categoryId
) {}
