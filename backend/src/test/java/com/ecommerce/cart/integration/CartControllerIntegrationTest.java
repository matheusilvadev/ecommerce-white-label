package com.ecommerce.cart.integration;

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
class CartControllerIntegrationTest {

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

    /** Registra um usuário BUYER e retorna o access token JWT real (com UUID como subject). */
    private String registerAndGetToken(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("email", email, "password", "StrongPass1!"))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
            .get("data").get("accessToken").asText();
    }

    /** Cria categoria, cria produto e o ativa. Retorna o productId. */
    private String createActiveProduct(String suffix) throws Exception {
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

        return productId;
    }

    // ── GET /cart ─────────────────────────────────────────────────────────────

    @Test
    void getCartShouldReturn200WithEmptyCartForNewUser() throws Exception {
        String token = registerAndGetToken("cart-get-empty@test.com");

        mockMvc.perform(get("/cart")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.items").isEmpty())
            .andExpect(jsonPath("$.data.total").value(0));
    }

    @Test
    void getCartShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(get("/cart"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void getCartShouldReturn403ForAdmin() throws Exception {
        mockMvc.perform(get("/cart").with(adminJwt()))
            .andExpect(status().isForbidden());
    }

    // ── POST /cart/items ──────────────────────────────────────────────────────

    @Test
    void addItemShouldReturn201WithCartForBuyer() throws Exception {
        String token     = registerAndGetToken("cart-add@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 2))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.items[0].productId").value(productId))
            .andExpect(jsonPath("$.data.items[0].quantity").value(2))
            .andExpect(jsonPath("$.data.items[0].unitPrice").value(99.90));
    }

    @Test
    void addItemShouldIncrementQuantityWhenProductAlreadyInCart() throws Exception {
        String token     = registerAndGetToken("cart-increment@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 2))));

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 3))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.items[0].quantity").value(5));
    }

    @Test
    void addItemShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(post("/cart/items")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", UUID_ZERO, "quantity", 1))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void addItemShouldReturn403ForAdmin() throws Exception {
        mockMvc.perform(post("/cart/items")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", UUID_ZERO, "quantity", 1))))
            .andExpect(status().isForbidden());
    }

    @Test
    void addItemShouldReturn400WhenQuantityIsZero() throws Exception {
        String token = registerAndGetToken("cart-add-zero@test.com");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", UUID_ZERO, "quantity", 0))))
            .andExpect(status().isBadRequest());
    }

    @Test
    void addItemShouldReturn404WhenProductDoesNotExist() throws Exception {
        String token = registerAndGetToken("cart-add-404@test.com");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", UUID_ZERO, "quantity", 1))))
            .andExpect(status().isNotFound());
    }

    // ── PUT /cart/items/{productId} ───────────────────────────────────────────

    @Test
    void updateItemShouldReturn200WithUpdatedQuantity() throws Exception {
        String token     = registerAndGetToken("cart-update@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 2))));

        mockMvc.perform(put("/cart/items/" + productId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("quantity", 7))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items[0].quantity").value(7));
    }

    @Test
    void updateItemShouldRemoveItemWhenQuantityIsZero() throws Exception {
        String token     = registerAndGetToken("cart-update-zero@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 2))));

        mockMvc.perform(put("/cart/items/" + productId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("quantity", 0))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void updateItemShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(put("/cart/items/" + UUID_ZERO)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("quantity", 1))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void updateItemShouldReturn404WhenItemNotInCart() throws Exception {
        String token = registerAndGetToken("cart-update-404@test.com");

        mockMvc.perform(put("/cart/items/" + UUID_ZERO)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("quantity", 1))))
            .andExpect(status().isNotFound());
    }

    // ── DELETE /cart/items/{productId} ────────────────────────────────────────

    @Test
    void removeItemShouldReturn204ForBuyer() throws Exception {
        String token     = registerAndGetToken("cart-remove@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 1))));

        mockMvc.perform(delete("/cart/items/" + productId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNoContent());
    }

    @Test
    void removeItemShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(delete("/cart/items/" + UUID_ZERO))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void removeItemShouldReturn204EvenWhenItemNotInCart() throws Exception {
        String token = registerAndGetToken("cart-remove-noop@test.com");

        mockMvc.perform(delete("/cart/items/" + UUID_ZERO)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNoContent());
    }

    // ── DELETE /cart ──────────────────────────────────────────────────────────

    @Test
    void clearCartShouldReturn204ForBuyer() throws Exception {
        String token     = registerAndGetToken("cart-clear@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 2))));

        mockMvc.perform(delete("/cart")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isNoContent());

        // Confirma que o carrinho ficou vazio
        mockMvc.perform(get("/cart").header("Authorization", "Bearer " + token))
            .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void clearCartShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(delete("/cart"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void clearCartShouldReturn204EvenWhenAlreadyEmpty() throws Exception {
        String token = registerAndGetToken("cart-clear-empty@test.com");

        mockMvc.perform(delete("/cart").header("Authorization", "Bearer " + token))
            .andExpect(status().isNoContent());
    }

    // ── isolamento entre usuários ─────────────────────────────────────────────

    @Test
    void eachUserShouldHaveIsolatedCart() throws Exception {
        String tokenA    = registerAndGetToken("cart-iso-a@test.com");
        String tokenB    = registerAndGetToken("cart-iso-b@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        // Usuário A adiciona item
        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + tokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 3))));

        // Carrinho do usuário B deve estar vazio
        mockMvc.perform(get("/cart").header("Authorization", "Bearer " + tokenB))
            .andExpect(jsonPath("$.data.items").isEmpty());
    }

    // ── total ─────────────────────────────────────────────────────────────────

    @Test
    void cartTotalShouldReflectItemsInCart() throws Exception {
        String token     = registerAndGetToken("cart-total@test.com");
        String productId = createActiveProduct(System.nanoTime() + "");

        MvcResult result = mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 2))))
            .andExpect(status().isCreated())
            .andReturn();

        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
        double total = data.get("total").asDouble();
        assertThat(total).isEqualTo(199.80, org.assertj.core.data.Offset.offset(0.001));
    }

    private static final String UUID_ZERO = "00000000-0000-0000-0000-000000000000";
}
