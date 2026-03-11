package com.ecommerce.report.application.query;

import java.time.Instant;

public record SalesReportQuery(Instant from, Instant to) {}
