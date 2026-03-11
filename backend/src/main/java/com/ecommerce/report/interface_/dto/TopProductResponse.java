package com.ecommerce.report.interface_.dto;

import com.ecommerce.report.application.dto.TopProductResult;

import java.math.BigDecimal;
import java.util.UUID;

public record TopProductResponse(
        UUID productId,
        String productName,
        long totalQuantitySold,
        BigDecimal totalRevenue) {

    public static TopProductResponse from(TopProductResult result) {
        return new TopProductResponse(
                result.productId(),
                result.productName(),
                result.totalQuantitySold(),
                result.totalRevenue());
    }
}
