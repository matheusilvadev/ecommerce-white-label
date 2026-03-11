package com.ecommerce.report.infrastructure.jdbc;

import com.ecommerce.report.application.dto.SalesReportResult;
import com.ecommerce.report.application.port.SalesReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;

@Repository
@RequiredArgsConstructor
public class SalesReportJdbcAdapter implements SalesReportRepository {

    private final JdbcTemplate jdbc;

    private static final String SQL = """
            SELECT
              COALESCE(SUM(total), 0)   AS total_revenue,
              COUNT(*)                  AS order_count,
              COALESCE(AVG(total), 0)   AS avg_order_value
            FROM orders
            WHERE status != 'CANCELLED'
              AND created_at >= ?
              AND created_at < ?
            """;

    @Override
    public SalesReportResult getSalesReport(Instant from, Instant to) {
        return jdbc.queryForObject(SQL, (rs, rowNum) -> new SalesReportResult(
                rs.getBigDecimal("total_revenue"),
                rs.getLong("order_count"),
                rs.getBigDecimal("avg_order_value")
        ), java.sql.Timestamp.from(from), java.sql.Timestamp.from(to));
    }
}
