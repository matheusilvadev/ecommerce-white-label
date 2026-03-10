package com.ecommerce.catalog.application.command;

import java.util.UUID;

public record UpdateCategoryCommand(UUID id, String name) {}
