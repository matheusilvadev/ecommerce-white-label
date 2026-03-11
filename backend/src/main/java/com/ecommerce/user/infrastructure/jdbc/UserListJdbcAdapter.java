package com.ecommerce.user.infrastructure.jdbc;

import com.ecommerce.user.application.dto.UserSummary;
import com.ecommerce.user.application.port.UserListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class UserListJdbcAdapter implements UserListRepository {

    private final JdbcTemplate jdbc;

    private static final String COUNT_SQL = """
        SELECT COUNT(*) FROM users u
        JOIN auth_users a ON a.id = u.id
        """;

    private static final String SELECT_SQL = """
        SELECT u.id, u.email, u.name, u.phone, u.email_verified, u.created_at,
               a.role
        FROM users u
        JOIN auth_users a ON a.id = u.id
        ORDER BY u.created_at DESC
        LIMIT ? OFFSET ?
        """;

    @Override
    public Page<UserSummary> findAll(Pageable pageable) {
        Long total = jdbc.queryForObject(COUNT_SQL, Long.class);
        if (total == null) total = 0L;

        List<UserSummary> content = jdbc.query(
            SELECT_SQL,
            (rs, rowNum) -> new UserSummary(
                UUID.fromString(rs.getString("id")),
                rs.getString("email"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("role"),
                rs.getBoolean("email_verified"),
                rs.getTimestamp("created_at").toInstant()
            ),
            pageable.getPageSize(),
            pageable.getOffset()
        );

        return new PageImpl<>(content, pageable, total);
    }
}
