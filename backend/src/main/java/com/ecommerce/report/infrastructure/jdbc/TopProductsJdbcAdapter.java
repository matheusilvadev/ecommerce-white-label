package com.ecommerce.report.infrastructure.jdbc;

import com.ecommerce.report.application.dto.TopProductResult;
import com.ecommerce.report.application.port.TopProductsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TopProductsJdbcAdapter implements TopProductsRepository {

    private final JdbcTemplate jdbc;

    private static final String SQL = """
            SELECT
              oi.product_id,
              oi.product_name,
              SUM(oi.quantity)                     AS total_quantity,
              SUM(oi.quantity * oi.unit_price)     AS total_revenue
            FROM order_items oi
            JOIN orders o ON oi.order_id = o.id
            WHERE o.status != 'CANCELLED'
            GROUP BY oi.product_id, oi.product_name
            ORDER BY total_quantity DESC
            LIMIT ?
            """;

    @Override
    public List<TopProductResult> getTopProducts(int limit) {
        return jdbc.query(SQL, (rs, rowNum) -> new TopProductResult(
                rs.getObject("product_id", UUID.class),
                rs.getString("product_name"),
                rs.getLong("total_quantity"),
                rs.getBigDecimal("total_revenue")
        ), limit);
    }
}
