package com.ecommerce.auth.integration;

import com.ecommerce.auth.interface_.dto.LoginRequest;
import com.ecommerce.auth.interface_.dto.RegisterRequest;
import com.ecommerce.support.TestJwtConfig;
import com.ecommerce.support.TestcontainersConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfig.class)
class AuthControllerIntegrationTest {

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

    private Cookie performRegisterAndGetRefreshCookie(String email) throws Exception {
        var request = new RegisterRequest(email, "StrongPass1!");
        MvcResult result = mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andReturn();
        return result.getResponse().getCookie("refreshToken");
    }

    // ── Registro ─────────────────────────────────────────────────────────────

    @Test
    void registerShouldReturn201WithAccessTokenInBody() throws Exception {
        var request = new RegisterRequest("newuser@test.com", "StrongPass1!");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    void registerShouldSetHttpOnlyRefreshTokenCookie() throws Exception {
        var request = new RegisterRequest("cookie@test.com", "StrongPass1!");

        MvcResult result = mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isCreated())
            .andReturn();

        Cookie refreshCookie = result.getResponse().getCookie("refreshToken");
        assertThat(refreshCookie).isNotNull();
        assertThat(refreshCookie.isHttpOnly()).isTrue();
        assertThat(refreshCookie.getSecure()).isTrue();
        assertThat(refreshCookie.getAttribute("SameSite")).isEqualTo("Strict");
    }

    @Test
    void registerShouldReturn422WhenEmailAlreadyExists() throws Exception {
        var request = new RegisterRequest("duplicate@test.com", "StrongPass1!");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_EXISTS"));
    }

    @Test
    void registerShouldReturn400WhenEmailIsBlank() throws Exception {
        var request = new RegisterRequest("", "StrongPass1!");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void registerShouldReturn400WhenEmailIsInvalid() throws Exception {
        var request = new RegisterRequest("not-an-email", "StrongPass1!");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void registerShouldReturn400WhenPasswordIsBlank() throws Exception {
        var request = new RegisterRequest("user@test.com", "");

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
            .andExpect(status().isBadRequest());
    }

    // ── Login ────────────────────────────────────────────────────────────────

    @Test
    void loginShouldReturn200WithAccessTokenAndCookie() throws Exception {
        // Arrange: registrar o usuário primeiro
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new RegisterRequest("login@test.com", "StrongPass1!"))))
            .andExpect(status().isCreated());

        // Act + Assert
        MvcResult result = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new LoginRequest("login@test.com", "StrongPass1!"))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
            .andReturn();

        Cookie cookie = result.getResponse().getCookie("refreshToken");
        assertThat(cookie).isNotNull();
        assertThat(cookie.isHttpOnly()).isTrue();
    }

    @Test
    void loginShouldReturn401WithGenericMessageForWrongPassword() throws Exception {
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new RegisterRequest("wrongpass@test.com", "StrongPass1!"))))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new LoginRequest("wrongpass@test.com", "WrongPass999!"))))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void loginShouldReturn401WithGenericMessageForUnknownEmail() throws Exception {
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new LoginRequest("nobody@test.com", "AnyPass1!"))))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void loginErrorMessageMustBeIdenticalForNotFoundAndWrongPassword() throws Exception {
        // Garantia de anti-enumeração no nível HTTP
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new RegisterRequest("antienum@test.com", "StrongPass1!"))))
            .andExpect(status().isCreated());

        MvcResult notFound = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new LoginRequest("nobody@test.com", "Pass1!"))))
            .andReturn();

        MvcResult wrongPass = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(new LoginRequest("antienum@test.com", "WrongPass1!"))))
            .andReturn();

        String bodyNotFound = notFound.getResponse().getContentAsString();
        String bodyWrongPass = wrongPass.getResponse().getContentAsString();
        assertThat(bodyNotFound).isEqualTo(bodyWrongPass);
    }

    // ── Refresh ──────────────────────────────────────────────────────────────

    @Test
    void refreshShouldReturn200WithNewAccessToken() throws Exception {
        Cookie refreshCookie = performRegisterAndGetRefreshCookie("refresh@test.com");
        assertThat(refreshCookie).isNotNull();

        mockMvc.perform(post("/auth/refresh")
                .cookie(refreshCookie))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.accessToken").isNotEmpty());
    }

    @Test
    void refreshShouldRotateTheRefreshTokenCookie() throws Exception {
        Cookie oldCookie = performRegisterAndGetRefreshCookie("rotate@test.com");
        assertThat(oldCookie).isNotNull();

        MvcResult result = mockMvc.perform(post("/auth/refresh")
                .cookie(oldCookie))
            .andExpect(status().isOk())
            .andReturn();

        Cookie newCookie = result.getResponse().getCookie("refreshToken");
        assertThat(newCookie).isNotNull();
        assertThat(newCookie.getValue()).isNotEqualTo(oldCookie.getValue());
    }

    @Test
    void refreshShouldReturn401WhenCookieIsAbsent() throws Exception {
        mockMvc.perform(post("/auth/refresh"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void refreshShouldReturn401WhenCookieIsInvalid() throws Exception {
        var fakeCookie = new Cookie("refreshToken", "invalid-token-value");

        mockMvc.perform(post("/auth/refresh")
                .cookie(fakeCookie))
            .andExpect(status().isUnauthorized());
    }

    // ── Logout ───────────────────────────────────────────────────────────────

    @Test
    void logoutShouldReturn204AndClearCookie() throws Exception {
        Cookie refreshCookie = performRegisterAndGetRefreshCookie("logout@test.com");
        assertThat(refreshCookie).isNotNull();

        MvcResult result = mockMvc.perform(post("/auth/logout")
                .cookie(refreshCookie))
            .andExpect(status().isNoContent())
            .andReturn();

        Cookie clearedCookie = result.getResponse().getCookie("refreshToken");
        assertThat(clearedCookie).isNotNull();
        assertThat(clearedCookie.getMaxAge()).isZero();
    }

    @Test
    void logoutShouldReturn204EvenWithInvalidToken() throws Exception {
        // Idempotência: logout com token inválido não deve retornar erro
        var fakeCookie = new Cookie("refreshToken", "already-expired-or-nonexistent");

        mockMvc.perform(post("/auth/logout")
                .cookie(fakeCookie))
            .andExpect(status().isNoContent());
    }

    @Test
    void refreshShouldReturn401AfterLogout() throws Exception {
        Cookie refreshCookie = performRegisterAndGetRefreshCookie("logoutcheck@test.com");
        assertThat(refreshCookie).isNotNull();

        mockMvc.perform(post("/auth/logout").cookie(refreshCookie))
            .andExpect(status().isNoContent());

        mockMvc.perform(post("/auth/refresh").cookie(refreshCookie))
            .andExpect(status().isUnauthorized());
    }

    // ── Rate Limiting ────────────────────────────────────────────────────────

    @Test
    void loginShouldReturn429AfterExceedingRateLimit() throws Exception {
        var request = toJson(new LoginRequest("ratelimit@test.com", "WrongPass!"));

        // Dispara requisições até atingir o limite (configurado em 5/min por IP)
        int limit = 5;
        for (int i = 0; i < limit; i++) {
            mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Forwarded-For", "192.168.99.1")
                    .content(request))
                .andExpect(status().isUnauthorized()); // tentativas dentro do limite
        }

        // A próxima deve ser barrada pelo rate limiter
        mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", "192.168.99.1")
                .content(request))
            .andExpect(status().isTooManyRequests());
    }

    @Test
    void registerShouldReturn429AfterExceedingRateLimit() throws Exception {
        int limit = 5;
        for (int i = 0; i < limit; i++) {
            var req = toJson(new RegisterRequest("rl" + i + "@test.com", "StrongPass1!"));
            mockMvc.perform(post("/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Forwarded-For", "192.168.99.2")
                    .content(req));
        }

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Forwarded-For", "192.168.99.2")
                .content(toJson(new RegisterRequest("overflow@test.com", "StrongPass1!"))))
            .andExpect(status().isTooManyRequests());
    }
}
