package com.ecommerce.report.application.dto;

import java.math.BigDecimal;

public record SalesReportResult(
        BigDecimal totalRevenue,
        long orderCount,
        BigDecimal averageOrderValue) {}
