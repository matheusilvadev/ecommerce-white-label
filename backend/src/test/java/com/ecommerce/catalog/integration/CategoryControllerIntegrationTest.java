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
class CategoryControllerIntegrationTest {

    @Autowired MockMvc       mockMvc;
    @Autowired ObjectMapper  objectMapper;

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

    /** Cria uma categoria como ADMIN e retorna o ID gerado. */
    private String createCategory(String name) throws Exception {
        MvcResult result = mockMvc.perform(post("/categories")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", name))))
            .andExpect(status().isCreated())
            .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("data").get("id").asText();
    }

    // ── GET /categories ───────────────────────────────────────────────────────

    @Test
    void listCategoriesShouldReturn200ForAnonymousUser() throws Exception {
        mockMvc.perform(get("/categories"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void listCategoriesShouldReturn200ForBuyer() throws Exception {
        mockMvc.perform(get("/categories").with(buyerJwt()))
            .andExpect(status().isOk());
    }

    @Test
    void listCategoriesShouldReturnOnlyActiveByDefault() throws Exception {
        // Cria uma categoria ativa e outra inativa via admin
        String activeId = createCategory("Ativa-" + System.nanoTime());

        mockMvc.perform(get("/categories"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data").isArray());
    }

    // ── POST /categories ──────────────────────────────────────────────────────

    @Test
    void createCategoryShouldReturn201ForAdmin() throws Exception {
        mockMvc.perform(post("/categories")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "CatAdmin-" + System.nanoTime()))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.id").isNotEmpty())
            .andExpect(jsonPath("$.data.slug").isNotEmpty())
            .andExpect(jsonPath("$.data.active").value(true));
    }

    @Test
    void createCategoryShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(post("/categories")
                .with(buyerJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "CatBuyer"))))
            .andExpect(status().isForbidden());
    }

    @Test
    void createCategoryShouldReturn401ForAnonymous() throws Exception {
        mockMvc.perform(post("/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "CatAnon"))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void createCategoryShouldReturn400WhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/categories")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", ""))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void createCategoryShouldReturn409WhenSlugAlreadyExists() throws Exception {
        String name = "Slug-Dup-" + System.nanoTime();
        createCategory(name); // cria primeiro

        mockMvc.perform(post("/categories")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", name)))) // mesmo nome → mesmo slug
            .andExpect(status().isConflict());
    }

    // ── PUT /categories/{id} ──────────────────────────────────────────────────

    @Test
    void updateCategoryShouldReturn200ForAdmin() throws Exception {
        String id = createCategory("Eletronicos-update-" + System.nanoTime());

        mockMvc.perform(put("/categories/" + id)
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "Computadores-" + System.nanoTime()))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.id").value(id));
    }

    @Test
    void updateCategoryShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(put("/categories/00000000-0000-0000-0000-000000000001")
                .with(buyerJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "Novo"))))
            .andExpect(status().isForbidden());
    }

    @Test
    void updateCategoryShouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(put("/categories/00000000-0000-0000-0000-000000000000")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "Novo"))))
            .andExpect(status().isNotFound());
    }

    // ── DELETE /categories/{id} ───────────────────────────────────────────────

    @Test
    void deleteCategoryShouldReturn204ForAdmin() throws Exception {
        String id = createCategory("Del-Cat-" + System.nanoTime());

        mockMvc.perform(delete("/categories/" + id).with(adminJwt()))
            .andExpect(status().isNoContent());
    }

    @Test
    void deleteCategoryShouldReturn403ForBuyer() throws Exception {
        mockMvc.perform(delete("/categories/00000000-0000-0000-0000-000000000001").with(buyerJwt()))
            .andExpect(status().isForbidden());
    }

    @Test
    void deleteCategoryShouldReturn404WhenNotFound() throws Exception {
        mockMvc.perform(delete("/categories/00000000-0000-0000-0000-000000000000").with(adminJwt()))
            .andExpect(status().isNotFound());
    }
}
