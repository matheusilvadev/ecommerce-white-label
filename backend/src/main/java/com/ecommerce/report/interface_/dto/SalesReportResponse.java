package com.ecommerce.report.interface_.dto;

import com.ecommerce.report.application.dto.SalesReportResult;

import java.math.BigDecimal;

public record SalesReportResponse(
        BigDecimal totalRevenue,
        long orderCount,
        BigDecimal averageOrderValue) {

    public static SalesReportResponse from(SalesReportResult result) {
        return new SalesReportResponse(
                result.totalRevenue(),
                result.orderCount(),
                result.averageOrderValue());
    }
}
