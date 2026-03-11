package com.ecommerce.cart.interface_.dto;

import jakarta.validation.constraints.Min;

public record UpdateItemRequest(@Min(0) int quantity) {}
