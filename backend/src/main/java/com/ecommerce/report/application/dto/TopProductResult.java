package com.ecommerce.report.application.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TopProductResult(
        UUID productId,
        String productName,
        long totalQuantitySold,
        BigDecimal totalRevenue) {}
