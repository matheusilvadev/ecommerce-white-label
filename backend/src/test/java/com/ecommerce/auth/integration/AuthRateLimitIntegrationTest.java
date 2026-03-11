package com.ecommerce.auth.integration;

import com.ecommerce.auth.interface_.dto.LoginRequest;
import com.ecommerce.auth.interface_.dto.RegisterRequest;
import com.ecommerce.support.NoopStorageConfig;
import com.ecommerce.support.NoopEmailConfig;
import com.ecommerce.support.TestJwtConfig;
import com.ecommerce.support.TestcontainersConfig;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Testes de rate limiting isolados em contexto próprio com capacity=5,
 * evitando interferência nos demais testes de integração (que usam capacity=100).
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"auth.rate-limit.capacity=5", "auth.rate-limit.refill-duration-seconds=60"}
)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopStorageConfig.class, NoopEmailConfig.class})
class AuthRateLimitIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    @DynamicPropertySource
    static void jwtProperties(DynamicPropertyRegistry registry) {
        registry.add("jwt.private-key", TestJwtConfig::privateKeyPem);
        registry.add("jwt.public-key", TestJwtConfig::publicKeyPem);
    }

    private String toJson(Object obj) throws Exception {
        return objectMapper.writeValueAsString(obj);
    }

    @Test
    void loginShouldReturn429AfterExceedingRateLimit() throws Exception {
        var request = toJson(new LoginRequest("ratelimit@test.com", "WrongPass!"));

        // Dispara requisições até atingir o limite (capacity=5 neste contexto)
        int limit = 5;
        for (int i = 0; i < limit; i++) {
            mockMvc.perform(post("/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-Forwarded-For", "192.168.99.1")
                    .content(request))
                .andExpect(status().isUnauthorized());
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
