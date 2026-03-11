package com.ecommerce.order.integration;

import com.ecommerce.support.NoopStorageConfig;
import com.ecommerce.support.NoopEmailConfig;
import com.ecommerce.support.TestJwtConfig;
import com.ecommerce.support.TestcontainersConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopStorageConfig.class, NoopEmailConfig.class})
class OrderControllerIntegrationTest {

    @Autowired MockMvc      mockMvc;
    @Autowired ObjectMapper objectMapper;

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
                .content(toJson(Map.of("name", "Cat-" + suffix))))
            .andExpect(status().isCreated())
            .andReturn();
        String categoryId = objectMapper.readTree(catResult.getResponse().getContentAsString())
            .get("data").get("id").asText();

        MvcResult prodResult = mockMvc.perform(post("/products")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",        "Produto-" + suffix,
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

    private Map<String, Object> shippingAddress() {
        return Map.of(
            "street",  "Rua das Flores",
            "number",  "123",
            "city",    "São Paulo",
            "state",   "SP",
            "zipCode", "01310-100",
            "country", "BR"
        );
    }

    private String placeOrder(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("shippingAddress", shippingAddress()))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
            .get("data").get("id").asText();
    }

    // ── POST /orders ──────────────────────────────────────────────────────────

    @Test
    void placeOrderShouldReturn201WithOrderForBuyer() throws Exception {
        String token     = registerAndGetToken("order-place@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 10);
        addToCart(token, productId, 2);

        mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("shippingAddress", shippingAddress()))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.id").isNotEmpty())
            .andExpect(jsonPath("$.data.status").value("PENDING"))
            .andExpect(jsonPath("$.data.items[0].productId").value(productId))
            .andExpect(jsonPath("$.data.items[0].quantity").value(2))
            .andExpect(jsonPath("$.data.total").value(199.80));
    }

    @Test
    void placeOrderShouldReduceProductStock() throws Exception {
        String token     = registerAndGetToken("order-stock@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 10);
        addToCart(token, productId, 3);
        placeOrder(token);

        mockMvc.perform(get("/products/" + productId).with(adminJwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.stockQuantity").value(7));
    }

    @Test
    void placeOrderShouldClearCart() throws Exception {
        String token     = registerAndGetToken("order-clear-cart@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        placeOrder(token);

        mockMvc.perform(get("/cart").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void placeOrderShouldReturn422WhenCartIsEmpty() throws Exception {
        String token = registerAndGetToken("order-empty-cart@test.com");

        mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("shippingAddress", shippingAddress()))))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void placeOrderShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("shippingAddress", shippingAddress()))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void placeOrderShouldReturn403ForAdmin() throws Exception {
        mockMvc.perform(post("/orders")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("shippingAddress", shippingAddress()))))
            .andExpect(status().isForbidden());
    }

    @Test
    void placeOrderShouldReturn400WhenShippingAddressIsMissing() throws Exception {
        String token = registerAndGetToken("order-no-addr@test.com");

        mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest());
    }

    // ── GET /orders ───────────────────────────────────────────────────────────

    @Test
    void listOrdersShouldReturn200WithPaginatedOrders() throws Exception {
        String token     = registerAndGetToken("order-list@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 20);
        addToCart(token, productId, 1);
        placeOrder(token);

        mockMvc.perform(get("/orders").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isArray())
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void listOrdersShouldReturn200WithEmptyListForNewUser() throws Exception {
        String token = registerAndGetToken("order-list-empty@test.com");

        mockMvc.perform(get("/orders").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content").isEmpty());
    }

    @Test
    void listOrdersShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(get("/orders"))
            .andExpect(status().isUnauthorized());
    }

    // ── GET /orders/{id} ──────────────────────────────────────────────────────

    @Test
    void getOrderShouldReturn200WithOrderDetailsForOwner() throws Exception {
        String token     = registerAndGetToken("order-get@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        String orderId = placeOrder(token);

        mockMvc.perform(get("/orders/" + orderId).header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.id").value(orderId))
            .andExpect(jsonPath("$.data.status").value("PENDING"))
            .andExpect(jsonPath("$.data.shippingAddress.street").value("Rua das Flores"));
    }

    @Test
    void getOrderShouldReturn404WhenOrderBelongsToAnotherUser() throws Exception {
        String tokenA    = registerAndGetToken("order-idor-a@test.com");
        String tokenB    = registerAndGetToken("order-idor-b@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(tokenA, productId, 1);
        String orderId = placeOrder(tokenA);

        // Usuário B tenta ver pedido do usuário A — não pode vazar a existência
        mockMvc.perform(get("/orders/" + orderId).header("Authorization", "Bearer " + tokenB))
            .andExpect(status().isNotFound());
    }

    @Test
    void getOrderShouldReturn200ForAdmin() throws Exception {
        String token     = registerAndGetToken("order-get-admin@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        String orderId = placeOrder(token);

        mockMvc.perform(get("/orders/" + orderId).with(adminJwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.id").value(orderId));
    }

    @Test
    void getOrderShouldReturn404ForNonExistentOrder() throws Exception {
        String token = registerAndGetToken("order-get-404@test.com");

        mockMvc.perform(get("/orders/00000000-0000-0000-0000-000000000000")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNotFound());
    }

    // ── POST /orders/{id}/cancel ──────────────────────────────────────────────

    @Test
    void cancelOrderShouldReturn200AndRestoreStock() throws Exception {
        String token     = registerAndGetToken("order-cancel@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 2);
        String orderId = placeOrder(token);

        mockMvc.perform(post("/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("CANCELLED"));

        // Verifica que o estoque foi restaurado
        mockMvc.perform(get("/products/" + productId).with(adminJwt()))
            .andExpect(jsonPath("$.data.stockQuantity").value(5));
    }

    @Test
    void cancelOrderShouldReturn422WhenOrderIsAlreadyPaid() throws Exception {
        String token     = registerAndGetToken("order-cancel-paid@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        String orderId = placeOrder(token);

        // Admin avança o status para PAID
        mockMvc.perform(put("/orders/" + orderId + "/status")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("status", "PAID"))));

        mockMvc.perform(post("/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void cancelOrderShouldReturn404ForAnotherUsersOrder() throws Exception {
        String tokenA    = registerAndGetToken("order-cancel-idor-a@test.com");
        String tokenB    = registerAndGetToken("order-cancel-idor-b@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(tokenA, productId, 1);
        String orderId = placeOrder(tokenA);

        mockMvc.perform(post("/orders/" + orderId + "/cancel")
                .header("Authorization", "Bearer " + tokenB))
            .andExpect(status().isNotFound());
    }

    // ── PUT /orders/{id}/status ───────────────────────────────────────────────

    @Test
    void updateStatusShouldReturn200ForAdmin() throws Exception {
        String token     = registerAndGetToken("order-status@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        String orderId = placeOrder(token);

        mockMvc.perform(put("/orders/" + orderId + "/status")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("status", "PAID"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("PAID"));
    }

    @Test
    void updateStatusShouldReturn422ForInvalidTransition() throws Exception {
        String token     = registerAndGetToken("order-status-invalid@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        addToCart(token, productId, 1);
        String orderId = placeOrder(token);

        // PENDING → SHIPPED direto é inválido
        mockMvc.perform(put("/orders/" + orderId + "/status")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("status", "SHIPPED"))))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void updateStatusShouldReturn403ForBuyer() throws Exception {
        String token = registerAndGetToken("order-status-buyer@test.com");

        mockMvc.perform(put("/orders/00000000-0000-0000-0000-000000000000/status")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("status", "PAID"))))
            .andExpect(status().isForbidden());
    }

    // ── isolamento entre usuários ─────────────────────────────────────────────

    @Test
    void listOrdersShouldReturnOnlyOwnOrders() throws Exception {
        String tokenA    = registerAndGetToken("order-iso-a@test.com");
        String tokenB    = registerAndGetToken("order-iso-b@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 20);

        addToCart(tokenA, productId, 1);
        placeOrder(tokenA);

        // Usuário B não tem pedidos
        mockMvc.perform(get("/orders").header("Authorization", "Bearer " + tokenB))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(0));
    }
}
