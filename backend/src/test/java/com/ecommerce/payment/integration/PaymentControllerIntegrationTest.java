package com.ecommerce.payment.integration;

import com.ecommerce.payment.application.dto.PaymentIntentResult;
import com.ecommerce.payment.application.port.StripeGateway;
import com.ecommerce.support.NoopStorageConfig;
import com.ecommerce.support.NoopEmailConfig;
import com.ecommerce.support.TestJwtConfig;
import com.ecommerce.support.TestcontainersConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopStorageConfig.class, NoopEmailConfig.class})
class PaymentControllerIntegrationTest {

    @Autowired MockMvc      mockMvc;
    @Autowired ObjectMapper objectMapper;

    @MockBean StripeGateway stripeGateway;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.private-key", TestJwtConfig::privateKeyPem);
        registry.add("jwt.public-key",  TestJwtConfig::publicKeyPem);
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    private org.springframework.test.web.servlet.request.RequestPostProcessor adminJwt() {
        return user("admin").roles("ADMIN");
    }

    private String registerAndGetToken(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("email", email, "password", "StrongPass1!"))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
            .get("data").get("accessToken").asText();
    }

    private String createActiveProductWithStock(String suffix, int stock) throws Exception {
        MvcResult catResult = mockMvc.perform(post("/categories")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "Cat-pay-" + suffix))))
            .andExpect(status().isCreated())
            .andReturn();
        String categoryId = objectMapper.readTree(catResult.getResponse().getContentAsString())
            .get("data").get("id").asText();

        MvcResult prodResult = mockMvc.perform(post("/products")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",        "Prod-pay-" + suffix,
                    "description", "Desc",
                    "price",       Map.of("amount", "99.90", "currency", "BRL"),
                    "categoryId",  categoryId))))
            .andExpect(status().isCreated())
            .andReturn();
        String productId = objectMapper.readTree(prodResult.getResponse().getContentAsString())
            .get("data").get("id").asText();

        mockMvc.perform(put("/products/" + productId + "/activate").with(adminJwt()))
            .andExpect(status().isOk());
        mockMvc.perform(put("/products/" + productId + "/stock")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("delta", stock))))
            .andExpect(status().isOk());

        return productId;
    }

    private void addToCart(String token, String productId, int qty) throws Exception {
        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", qty))))
            .andExpect(status().isCreated());
    }

    private String placeOrder(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("shippingAddress", Map.of(
                    "street", "Rua A", "number", "1",
                    "city", "SP", "state", "SP",
                    "zipCode", "01310-100", "country", "BR")))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
            .get("data").get("id").asText();
    }

    // ── POST /payments/orders/{orderId} ───────────────────────────────────────

    @Test
    void shouldCreatePaymentIntentAndReturn201() throws Exception {
        String token     = registerAndGetToken("pay-create@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 10);
        addToCart(token, productId, 2);
        String orderId   = placeOrder(token);

        when(stripeGateway.createPaymentIntent(any(BigDecimal.class), any(), any(), any()))
            .thenReturn(new PaymentIntentResult("pi_test_001", "pi_test_001_secret_xyz"));

        mockMvc.perform(post("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.clientSecret").value("pi_test_001_secret_xyz"))
            .andExpect(jsonPath("$.data.orderId").value(orderId));
    }

    @Test
    void shouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(post("/payments/orders/" + UUID.randomUUID()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturn403ForAdmin() throws Exception {
        mockMvc.perform(post("/payments/orders/" + UUID.randomUUID())
                .with(adminJwt()))
            .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn404WhenOrderBelongsToAnotherUser() throws Exception {
        String tokenA    = registerAndGetToken("pay-idor-a@test.com");
        String tokenB    = registerAndGetToken("pay-idor-b@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(tokenA, productId, 1);
        String orderId   = placeOrder(tokenA);

        mockMvc.perform(post("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + tokenB))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404ForNonExistentOrder() throws Exception {
        String token = registerAndGetToken("pay-404@test.com");

        mockMvc.perform(post("/payments/orders/00000000-0000-0000-0000-000000000000")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn422WhenOrderIsAlreadyPaid() throws Exception {
        String token     = registerAndGetToken("pay-paid@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        String orderId   = placeOrder(token);

        // admin avança para PAID
        mockMvc.perform(put("/orders/" + orderId + "/status")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("status", "PAID"))));

        mockMvc.perform(post("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void shouldReturn422WhenPaymentAlreadyExistsForOrder() throws Exception {
        String token     = registerAndGetToken("pay-dup@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 10);
        addToCart(token, productId, 1);
        String orderId   = placeOrder(token);

        when(stripeGateway.createPaymentIntent(any(BigDecimal.class), any(), any(), any()))
            .thenReturn(new PaymentIntentResult("pi_test_dup", "pi_test_dup_secret"));

        // primeiro pagamento
        mockMvc.perform(post("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isCreated());

        // segundo pagamento — duplicado
        mockMvc.perform(post("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isUnprocessableEntity());
    }

    // ── GET /payments/orders/{orderId} ────────────────────────────────────────

    @Test
    void shouldReturn200WithPaymentStatusForOwner() throws Exception {
        String token     = registerAndGetToken("pay-get@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        String orderId   = placeOrder(token);

        when(stripeGateway.createPaymentIntent(any(BigDecimal.class), any(), any(), any()))
            .thenReturn(new PaymentIntentResult("pi_test_get", "pi_test_get_secret"));

        mockMvc.perform(post("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isCreated());

        mockMvc.perform(get("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("PENDING"))
            .andExpect(jsonPath("$.data.orderId").value(orderId));
    }

    @Test
    void shouldReturn404WhenPaymentNotFoundForOrder() throws Exception {
        String token = registerAndGetToken("pay-get-404@test.com");

        mockMvc.perform(get("/payments/orders/00000000-0000-0000-0000-000000000000")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
    }
}
