package com.ecommerce.report.infrastructure.jdbc;

import com.ecommerce.report.application.dto.OrdersByStatusResult;
import com.ecommerce.report.application.port.OrdersByStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class OrdersByStatusJdbcAdapter implements OrdersByStatusRepository {

    private final JdbcTemplate jdbc;

    private static final String SQL = """
            SELECT status, COUNT(*) AS count
            FROM orders
            GROUP BY status
            ORDER BY status
            """;

    @Override
    public List<OrdersByStatusResult> getOrdersByStatus() {
        return jdbc.query(SQL, (rs, rowNum) ->
                new OrdersByStatusResult(rs.getString("status"), rs.getLong("count")));
    }
}
