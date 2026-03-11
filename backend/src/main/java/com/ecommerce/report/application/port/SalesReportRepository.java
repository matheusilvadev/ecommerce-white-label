package com.ecommerce.report.application.port;

import com.ecommerce.report.application.dto.SalesReportResult;

import java.time.Instant;

public interface SalesReportRepository {
    SalesReportResult getSalesReport(Instant from, Instant to);
}
