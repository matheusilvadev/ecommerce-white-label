package com.ecommerce.report.integration;

import com.ecommerce.support.NoopEmailConfig;
import com.ecommerce.support.NoopStorageConfig;
import com.ecommerce.support.TestJwtConfig;
import com.ecommerce.support.TestcontainersConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopStorageConfig.class, NoopEmailConfig.class})
class ReportControllerIntegrationTest {

    @Autowired MockMvc      mockMvc;
    @Autowired JdbcTemplate jdbc;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.private-key", TestJwtConfig::privateKeyPem);
        registry.add("jwt.public-key",  TestJwtConfig::publicKeyPem);
    }

    @BeforeEach
    void cleanUp() {
        jdbc.execute("DELETE FROM order_items");
        jdbc.execute("DELETE FROM orders");
    }

    // ── Autorização ───────────────────────────────────────────────────────────

    @Test
    void shouldReturn403WhenBuyerAccessesSalesReport() throws Exception {
        mockMvc.perform(get("/reports/sales")
                        .param("from", "2024-01-01T00:00:00Z")
                        .param("to",   "2024-12-31T23:59:59Z")
                        .with(user("buyer").roles("BUYER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn403WhenBuyerAccessesTopProducts() throws Exception {
        mockMvc.perform(get("/reports/top-products")
                        .with(user("buyer").roles("BUYER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn403WhenBuyerAccessesOrdersByStatus() throws Exception {
        mockMvc.perform(get("/reports/orders-by-status")
                        .with(user("buyer").roles("BUYER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn401WhenUnauthenticated() throws Exception {
        mockMvc.perform(get("/reports/sales")
                        .param("from", "2024-01-01T00:00:00Z")
                        .param("to",   "2024-12-31T23:59:59Z"))
                .andExpect(status().isUnauthorized());
    }

    // ── Sales Report ──────────────────────────────────────────────────────────

    @Test
    void shouldReturnSalesReportForAdmin() throws Exception {
        UUID userId = UUID.randomUUID();
        insertOrder(UUID.randomUUID(), userId, "PAID", new BigDecimal("200.00"),
                Instant.parse("2024-06-15T10:00:00Z"));
        insertOrder(UUID.randomUUID(), userId, "DELIVERED", new BigDecimal("300.00"),
                Instant.parse("2024-06-20T10:00:00Z"));
        insertOrder(UUID.randomUUID(), userId, "CANCELLED", new BigDecimal("100.00"),
                Instant.parse("2024-06-25T10:00:00Z"));

        mockMvc.perform(get("/reports/sales")
                        .param("from", "2024-01-01T00:00:00Z")
                        .param("to",   "2024-12-31T23:59:59Z")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.orderCount").value(2))
                .andExpect(jsonPath("$.data.totalRevenue").value(closeTo(500.00, 0.01)));
    }

    // ── Top Products ──────────────────────────────────────────────────────────

    @Test
    void shouldReturnTopProductsForAdmin() throws Exception {
        UUID orderId = UUID.randomUUID();
        UUID userId  = UUID.randomUUID();
        insertOrder(orderId, userId, "PAID", new BigDecimal("150.00"),
                Instant.parse("2024-06-15T10:00:00Z"));
        insertOrderItem(orderId, UUID.randomUUID(), "Produto X", new BigDecimal("50.00"), 3);

        mockMvc.perform(get("/reports/top-products")
                        .param("limit", "5")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data[0].productName").value("Produto X"))
                .andExpect(jsonPath("$.data[0].totalQuantitySold").value(3));
    }

    @Test
    void shouldReturn422ForInvalidTopProductsLimit() throws Exception {
        mockMvc.perform(get("/reports/top-products")
                        .param("limit", "0")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isUnprocessableEntity());
    }

    // ── Orders by Status ──────────────────────────────────────────────────────

    @Test
    void shouldReturnOrdersByStatusForAdmin() throws Exception {
        UUID userId = UUID.randomUUID();
        insertOrder(UUID.randomUUID(), userId, "PENDING",   new BigDecimal("100.00"), Instant.now());
        insertOrder(UUID.randomUUID(), userId, "PAID",      new BigDecimal("200.00"), Instant.now());
        insertOrder(UUID.randomUUID(), userId, "CANCELLED", new BigDecimal("50.00"),  Instant.now());

        mockMvc.perform(get("/reports/orders-by-status")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(3))));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private void insertOrder(UUID id, UUID userId, String status,
                             BigDecimal total, Instant createdAt) {
        var ts = java.sql.Timestamp.from(createdAt);
        jdbc.update("""
            INSERT INTO orders
              (id, user_id, status, total,
               shipping_street, shipping_number, shipping_city,
               shipping_state, shipping_zip_code, shipping_country,
               created_at, updated_at)
            VALUES (?,?,?,?, 'Rua A','1','Cidade','SP','00000-000','BR', ?,?)
            """,
                id, userId, status, total, ts, ts);
    }

    private void insertOrderItem(UUID orderId, UUID productId,
                                 String name, BigDecimal unitPrice, int qty) {
        jdbc.update("""
            INSERT INTO order_items (id, order_id, product_id, product_name, unit_price, quantity)
            VALUES (?,?,?,?,?,?)
            """,
                UUID.randomUUID(), orderId, productId, name, unitPrice, qty);
    }
}
