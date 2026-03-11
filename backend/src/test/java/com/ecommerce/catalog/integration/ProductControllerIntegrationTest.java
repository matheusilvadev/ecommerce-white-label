package com.ecommerce.catalog.integration;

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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopStorageConfig.class, NoopEmailConfig.class})
class ProductControllerIntegrationTest {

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

    private org.springframework.test.web.servlet.request.RequestPostProcessor buyerJwt() {
        return user("buyer").roles("BUYER");
    }

    /** Cria uma categoria e retorna o ID. */
    private String createCategory(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/categories")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", name))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
            .get("data").get("id").asText();
    }

    /** Cria um produto inativo e retorna o ID. */
    private String createProduct(String name, String categoryId) throws Exception {
        MvcResult result = mockMvc.perform(post("/products")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",        name,
                    "description", "Descrição de " + name,
                    "price",       Map.of("amount", "99.90", "currency", "BRL"),
                    "categoryId",  categoryId))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
            .get("data").get("id").asText();
    }

    // ── POST /products ────────────────────────────────────────────────────────

    @Test
    void createProductShouldReturn201ForAdmin() throws Exception {
        String categoryId = createCategory("Cat-" + System.nanoTime());

        mockMvc.perform(post("/products")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",        "Produto-" + System.nanoTime(),
                    "description", "Desc",
                    "price",       Map.of("amount", "149.90", "currency", "BRL"),
                    "categoryId",  categoryId))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.id").isNotEmpty())
            .andExpect(jsonPath("$.data.active").value(false)); // produto nasce inativo
    }

    @Test
    void createProductShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(post("/products")
                .with(buyerJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",       "Produto",
                    "price",      Map.of("amount", "99.90", "currency", "BRL"),
                    "categoryId", "00000000-0000-0000-0000-000000000001"))))
            .andExpect(status().isForbidden());
    }

    @Test
    void createProductShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(post("/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "X"))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void createProductShouldReturn400WhenNameIsBlank() throws Exception {
        String categoryId = createCategory("Cat-blank-" + System.nanoTime());

        mockMvc.perform(post("/products")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",       "",
                    "price",      Map.of("amount", "99.90", "currency", "BRL"),
                    "categoryId", categoryId))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createProductShouldReturn404WhenCategoryDoesNotExist() throws Exception {
        mockMvc.perform(post("/products")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",       "Produto",
                    "price",      Map.of("amount", "99.90", "currency", "BRL"),
                    "categoryId", "00000000-0000-0000-0000-000000000000"))))
            .andExpect(status().isNotFound());
    }

    // ── GET /products ─────────────────────────────────────────────────────────

    @Test
    void listProductsShouldReturn200ForAnonymous() throws Exception {
        mockMvc.perform(get("/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void listProductsShouldReturnOnlyActiveProductsForPublicAccess() throws Exception {
        String categoryId = createCategory("Cat-list-" + System.nanoTime());
        String productId  = createProduct("Produto-inativo-" + System.nanoTime(), categoryId);
        // produto nasce inativo — não deve aparecer na listagem pública

        mockMvc.perform(get("/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[?(@.id == '" + productId + "')]").doesNotExist());
    }

    @Test
    void listProductsShouldReturnActiveProductForPublicAccess() throws Exception {
        String categoryId = createCategory("Cat-active-list-" + System.nanoTime());
        String productId  = createProduct("ProdAtivo-" + System.nanoTime(), categoryId);
        // ativa o produto
        mockMvc.perform(put("/products/" + productId + "/activate").with(adminJwt()))
            .andExpect(status().isOk());

        mockMvc.perform(get("/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[?(@.id == '" + productId + "')]").exists());
    }

    @Test
    void listProductsShouldFilterByCategoryId() throws Exception {
        String catA = createCategory("CatFilter-A-" + System.nanoTime());
        String catB = createCategory("CatFilter-B-" + System.nanoTime());
        String prodA = createProduct("ProdA-" + System.nanoTime(), catA);
        String prodB = createProduct("ProdB-" + System.nanoTime(), catB);
        // ativa ambos
        mockMvc.perform(put("/products/" + prodA + "/activate").with(adminJwt()));
        mockMvc.perform(put("/products/" + prodB + "/activate").with(adminJwt()));

        mockMvc.perform(get("/products?categoryId=" + catA))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data[?(@.id == '" + prodA + "')]").exists())
            .andExpect(jsonPath("$.data[?(@.id == '" + prodB + "')]").doesNotExist());
    }

    // ── GET /products/{id} ────────────────────────────────────────────────────

    @Test
    void getProductShouldReturn200ForActiveProduct() throws Exception {
        String categoryId = createCategory("Cat-get-" + System.nanoTime());
        String productId  = createProduct("Prod-get-" + System.nanoTime(), categoryId);
        mockMvc.perform(put("/products/" + productId + "/activate").with(adminJwt()));

        mockMvc.perform(get("/products/" + productId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.id").value(productId));
    }

    @Test
    void getProductShouldReturn404ForInactiveProductOnPublicAccess() throws Exception {
        String categoryId = createCategory("Cat-inactive-get-" + System.nanoTime());
        String productId  = createProduct("Prod-inactive-" + System.nanoTime(), categoryId);
        // produto permanece inativo

        mockMvc.perform(get("/products/" + productId))
            .andExpect(status().isNotFound());
    }

    @Test
    void getProductShouldReturn200ForInactiveProductAsAdmin() throws Exception {
        String categoryId = createCategory("Cat-adm-get-" + System.nanoTime());
        String productId  = createProduct("Prod-adm-" + System.nanoTime(), categoryId);
        // produto permanece inativo

        mockMvc.perform(get("/products/" + productId).with(adminJwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.active").value(false));
    }

    @Test
    void getProductShouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(get("/products/00000000-0000-0000-0000-000000000000"))
            .andExpect(status().isNotFound());
    }

    // ── PUT /products/{id} ────────────────────────────────────────────────────

    @Test
    void updateProductShouldReturn200ForAdmin() throws Exception {
        String categoryId = createCategory("Cat-upd-" + System.nanoTime());
        String productId  = createProduct("Prod-upd-" + System.nanoTime(), categoryId);

        mockMvc.perform(put("/products/" + productId)
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",        "Produto Atualizado",
                    "description", "Nova desc",
                    "price",       Map.of("amount", "199.90", "currency", "BRL"),
                    "categoryId",  categoryId))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.name").value("Produto Atualizado"));
    }

    @Test
    void updateProductShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(put("/products/00000000-0000-0000-0000-000000000001")
                .with(buyerJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",       "Produto",
                    "price",      Map.of("amount", "99.90", "currency", "BRL"),
                    "categoryId", "00000000-0000-0000-0000-000000000002"))))
            .andExpect(status().isForbidden());
    }

    // ── PUT /products/{id}/activate e /deactivate ─────────────────────────────

    @Test
    void activateProductShouldReturn200ForAdmin() throws Exception {
        String categoryId = createCategory("Cat-act-" + System.nanoTime());
        String productId  = createProduct("Prod-act-" + System.nanoTime(), categoryId);

        mockMvc.perform(put("/products/" + productId + "/activate").with(adminJwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    void deactivateProductShouldReturn200ForAdmin() throws Exception {
        String categoryId = createCategory("Cat-deact-" + System.nanoTime());
        String productId  = createProduct("Prod-deact-" + System.nanoTime(), categoryId);
        mockMvc.perform(put("/products/" + productId + "/activate").with(adminJwt()));

        mockMvc.perform(put("/products/" + productId + "/deactivate").with(adminJwt()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.active").value(false));
    }

    @Test
    void activateProductShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(put("/products/00000000-0000-0000-0000-000000000001/activate")
                .with(buyerJwt()))
            .andExpect(status().isForbidden());
    }

    // ── PUT /products/{id}/stock ──────────────────────────────────────────────

    @Test
    void updateStockShouldReturn200ForAdmin() throws Exception {
        String categoryId = createCategory("Cat-stock-" + System.nanoTime());
        String productId  = createProduct("Prod-stock-" + System.nanoTime(), categoryId);

        mockMvc.perform(put("/products/" + productId + "/stock")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("delta", 20))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.stockQuantity").value(20));
    }

    @Test
    void updateStockShouldReturn422WhenRemovingMoreThanAvailable() throws Exception {
        String categoryId = createCategory("Cat-stock-err-" + System.nanoTime());
        String productId  = createProduct("Prod-stock-err-" + System.nanoTime(), categoryId);
        // estoque = 0, tenta remover 5
        mockMvc.perform(put("/products/" + productId + "/stock")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("delta", -5))))
            .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void updateStockShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(put("/products/00000000-0000-0000-0000-000000000001/stock")
                .with(buyerJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("delta", 5))))
            .andExpect(status().isForbidden());
    }

    // ── DELETE /products/{id} ─────────────────────────────────────────────────

    @Test
    void deleteProductShouldReturn204ForAdmin() throws Exception {
        String categoryId = createCategory("Cat-del-" + System.nanoTime());
        String productId  = createProduct("Prod-del-" + System.nanoTime(), categoryId);

        mockMvc.perform(delete("/products/" + productId).with(adminJwt()))
            .andExpect(status().isNoContent());
    }

    @Test
    void deleteProductShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(delete("/products/00000000-0000-0000-0000-000000000001")
                .with(buyerJwt()))
            .andExpect(status().isForbidden());
    }

    @Test
    void deleteProductShouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(delete("/products/00000000-0000-0000-0000-000000000000").with(adminJwt()))
            .andExpect(status().isNotFound());
    }
}
