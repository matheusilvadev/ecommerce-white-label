package com.ecommerce.payment.integration;

import com.ecommerce.payment.application.dto.PaymentIntentResult;
import com.ecommerce.payment.application.dto.StripeWebhookEvent;
import com.ecommerce.payment.application.port.StripeGateway;
import com.ecommerce.shared.exception.BusinessException;
import org.springframework.http.HttpStatus;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfig.class, NoopStorageConfig.class, NoopEmailConfig.class})
class WebhookControllerIntegrationTest {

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
                .content(toJson(Map.of("name", "Cat-wh-" + suffix))))
            .andExpect(status().isCreated())
            .andReturn();
        String categoryId = objectMapper.readTree(catResult.getResponse().getContentAsString())
            .get("data").get("id").asText();

        MvcResult prodResult = mockMvc.perform(post("/products")
                .with(adminJwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",        "Prod-wh-" + suffix,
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

    private String placeOrder(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/orders")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("shippingAddress", Map.of(
                    "street", "Rua B", "number", "2",
                    "city", "SP", "state", "SP",
                    "zipCode", "01310-100", "country", "BR")))))
            .andExpect(status().isCreated())
            .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
            .get("data").get("id").asText();
    }

    private String createPaymentIntent(String token, String orderId, String intentId) throws Exception {
        when(stripeGateway.createPaymentIntent(any(BigDecimal.class), any(), any(), any()))
            .thenReturn(new PaymentIntentResult(intentId, intentId + "_secret"));

        mockMvc.perform(post("/payments/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isCreated());

        return intentId;
    }

    // ── POST /payments/webhook ────────────────────────────────────────────────

    @Test
    void shouldReturn200OnValidWebhookWithSucceededEvent() throws Exception {
        String token     = registerAndGetToken("wh-success@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 1))))
            .andExpect(status().isCreated());
        String orderId   = placeOrder(token);
        String intentId  = "pi_wh_success_" + System.nanoTime();
        createPaymentIntent(token, orderId, intentId);

        String eventId = "evt_success_" + System.nanoTime();
        StripeWebhookEvent event = new StripeWebhookEvent(
            eventId, "payment_intent.succeeded", intentId, new BigDecimal("99.90"), "BRL");
        when(stripeGateway.parseWebhookEvent(any(), any())).thenReturn(event);

        mockMvc.perform(post("/payments/webhook")
                .header("Stripe-Signature", "t=123,v1=abc")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"payment_intent.succeeded\"}"))
            .andExpect(status().isOk());
    }

    @Test
    void shouldReturn400OnInvalidWebhookSignature() throws Exception {
        when(stripeGateway.parseWebhookEvent(any(), eq("invalid_sig")))
            .thenThrow(new BusinessException("INVALID_SIGNATURE", "Assinatura inválida do webhook", HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/payments/webhook")
                .header("Stripe-Signature", "invalid_sig")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"payment_intent.succeeded\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn400WhenStripeSignatureHeaderIsMissing() throws Exception {
        mockMvc.perform(post("/payments/webhook")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"payment_intent.succeeded\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn200AndAdvanceOrderToPaidOnSucceededEvent() throws Exception {
        String token     = registerAndGetToken("wh-paid@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 10);
        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 2))))
            .andExpect(status().isCreated());
        String orderId   = placeOrder(token);
        String intentId  = "pi_wh_paid_" + System.nanoTime();
        createPaymentIntent(token, orderId, intentId);

        String eventId = "evt_paid_" + System.nanoTime();
        StripeWebhookEvent event = new StripeWebhookEvent(
            eventId, "payment_intent.succeeded", intentId, new BigDecimal("199.80"), "BRL");
        when(stripeGateway.parseWebhookEvent(any(), any())).thenReturn(event);

        mockMvc.perform(post("/payments/webhook")
                .header("Stripe-Signature", "t=123,v1=valid")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"payment_intent.succeeded\"}"))
            .andExpect(status().isOk());

        // pedido deve ser PAID agora
        mockMvc.perform(get("/orders/" + orderId)
                .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.status").value("PAID"));
    }

    @Test
    void shouldReturn200OnDuplicateWebhookEvent() throws Exception {
        String token     = registerAndGetToken("wh-idem@test.com");
        String productId = createActiveProductWithStock(System.nanoTime() + "", 5);
        mockMvc.perform(post("/cart/items")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("productId", productId, "quantity", 1))))
            .andExpect(status().isCreated());
        String orderId  = placeOrder(token);
        String intentId = "pi_wh_idem_" + System.nanoTime();
        createPaymentIntent(token, orderId, intentId);

        String eventId = "evt_idem_" + System.nanoTime();
        StripeWebhookEvent event = new StripeWebhookEvent(
            eventId, "payment_intent.succeeded", intentId, new BigDecimal("99.90"), "BRL");
        when(stripeGateway.parseWebhookEvent(any(), any())).thenReturn(event);

        // primeiro envio
        mockMvc.perform(post("/payments/webhook")
                .header("Stripe-Signature", "t=123,v1=valid")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"payment_intent.succeeded\"}"))
            .andExpect(status().isOk());

        // segundo envio — deve ser idempotente (200, sem erro)
        mockMvc.perform(post("/payments/webhook")
                .header("Stripe-Signature", "t=123,v1=valid")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"payment_intent.succeeded\"}"))
            .andExpect(status().isOk());
    }

    @Test
    void webhookShouldBeAccessibleWithoutJwt() throws Exception {
        // O endpoint /payments/webhook NÃO exige JWT
        String eventId = "evt_noauth_" + System.nanoTime();
        StripeWebhookEvent event = new StripeWebhookEvent(
            eventId, "customer.created", "pi_none", BigDecimal.ZERO, "BRL");
        when(stripeGateway.parseWebhookEvent(any(), any())).thenReturn(event);

        mockMvc.perform(post("/payments/webhook")
                .header("Stripe-Signature", "t=123,v1=valid")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"customer.created\"}"))
            .andExpect(status().isOk());
    }
}
