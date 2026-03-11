package com.ecommerce.user.integration;

import com.ecommerce.support.NoopStorageConfig;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopStorageConfig.class})
class UserControllerIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.private-key", TestJwtConfig::privateKeyPem);
        registry.add("jwt.public-key", TestJwtConfig::publicKeyPem);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    /** Registra um usuário e retorna o access token JWT. */
    private String registerAndGetToken(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("email", email, "password", "StrongPass1!"))))
            .andExpect(status().isCreated())
            .andReturn();

        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("data").get("accessToken").asText();
    }

    // ── GET /users/me ─────────────────────────────────────────────────────────

    @Test
    void getMeShouldReturn200WithProfileWhenAuthenticated() throws Exception {
        String token = registerAndGetToken("getme@test.com");

        mockMvc.perform(get("/users/me")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.email").value("getme@test.com"))
            .andExpect(jsonPath("$.data.id").isNotEmpty());
    }

    @Test
    void getMeShouldReturn401WhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/users/me"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void getMeShouldReturnNullNameAndPhoneForNewUser() throws Exception {
        String token = registerAndGetToken("newprofile@test.com");

        // name e phone são null para usuário recém-registrado;
        // com non_null inclusion, os campos não aparecem na resposta
        mockMvc.perform(get("/users/me")
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.name").doesNotExist())
            .andExpect(jsonPath("$.data.phone").doesNotExist());
    }

    // ── PUT /users/me ─────────────────────────────────────────────────────────

    @Test
    void putMeShouldReturn200WithUpdatedProfile() throws Exception {
        String token = registerAndGetToken("putme@test.com");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "João Silva", "phone", "+5511999999999"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.name").value("João Silva"))
            .andExpect(jsonPath("$.data.phone").value("+5511999999999"))
            .andExpect(jsonPath("$.data.email").value("putme@test.com"));
    }

    @Test
    void putMeShouldReturn401WhenNotAuthenticated() throws Exception {
        mockMvc.perform(put("/users/me")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "João Silva"))))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void putMeShouldReturn400WhenNameIsBlank() throws Exception {
        String token = registerAndGetToken("blankname@test.com");

        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", ""))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void putMeShouldReturn400WhenNameIsMissing() throws Exception {
        String token = registerAndGetToken("missingname@test.com");

        // body sem campo "name"
        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("phone", "+5511999999999"))))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    // ── Isolamento de perfil (anti-IDOR) ─────────────────────────────────────

    @Test
    void eachUserShouldSeeOnlyOwnProfile() throws Exception {
        String tokenA = registerAndGetToken("usera@test.com");
        String tokenB = registerAndGetToken("userb@test.com");

        // Atualiza perfil do usuário A
        mockMvc.perform(put("/users/me")
                .header("Authorization", "Bearer " + tokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("name", "Usuário A"))))
            .andExpect(status().isOk());

        // Usuário B vê o próprio email e não o nome de A
        mockMvc.perform(get("/users/me")
                .header("Authorization", "Bearer " + tokenB))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.email").value("userb@test.com"))
            .andExpect(jsonPath("$.data.name").doesNotExist());
    }
}
