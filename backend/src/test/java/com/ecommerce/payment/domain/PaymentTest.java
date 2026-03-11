package com.ecommerce.payment.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class PaymentTest {

    private static final UUID   ORDER_ID      = UUID.randomUUID();
    private static final UUID   USER_ID       = UUID.randomUUID();
    private static final String INTENT_ID     = "pi_test_123";
    private static final String CLIENT_SECRET = "pi_test_123_secret_abc";

    private Payment pendingPayment() {
        return Payment.create(ORDER_ID, USER_ID, new BigDecimal("199.80"), "BRL", INTENT_ID, CLIENT_SECRET);
    }

    // ── criação ───────────────────────────────────────────────────────────────

    @Test
    void shouldCreatePendingPaymentWithAllFields() {
        Payment payment = pendingPayment();

        assertThat(payment.getId()).isNotNull();
        assertThat(payment.getOrderId()).isEqualTo(ORDER_ID);
        assertThat(payment.getUserId()).isEqualTo(USER_ID);
        assertThat(payment.getAmount()).isEqualByComparingTo("199.80");
        assertThat(payment.getCurrency()).isEqualTo("BRL");
        assertThat(payment.getStripePaymentIntentId()).isEqualTo(INTENT_ID);
        assertThat(payment.getClientSecret()).isEqualTo(CLIENT_SECRET);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getCreatedAt()).isNotNull();
        assertThat(payment.getUpdatedAt()).isNotNull();
    }

    @Test
    void eachPaymentShouldHaveUniqueId() {
        Payment a = pendingPayment();
        Payment b = pendingPayment();
        assertThat(a.getId()).isNotEqualTo(b.getId());
    }

    // ── transições de status ──────────────────────────────────────────────────

    @Test
    void shouldTransitionFromPendingToSucceeded() {
        Payment payment = pendingPayment();
        payment.markSucceeded();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
    }

    @Test
    void shouldTransitionFromPendingToFailed() {
        Payment payment = pendingPayment();
        payment.markFailed();
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
    }

    @Test
    void shouldUpdateUpdatedAtOnStatusChange() throws InterruptedException {
        Payment payment = pendingPayment();
        var before = payment.getUpdatedAt();
        Thread.sleep(1);
        payment.markSucceeded();
        assertThat(payment.getUpdatedAt()).isAfterOrEqualTo(before);
    }

    // ── estados terminais ─────────────────────────────────────────────────────

    @Test
    void shouldThrowWhenMarkingSucceededAgain() {
        Payment payment = pendingPayment();
        payment.markSucceeded();

        assertThatThrownBy(payment::markSucceeded)
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowWhenMarkingFailedAfterSucceeded() {
        Payment payment = pendingPayment();
        payment.markSucceeded();

        assertThatThrownBy(payment::markFailed)
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowWhenMarkingSucceededAfterFailed() {
        Payment payment = pendingPayment();
        payment.markFailed();

        assertThatThrownBy(payment::markSucceeded)
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldThrowWhenMarkingFailedAgain() {
        Payment payment = pendingPayment();
        payment.markFailed();

        assertThatThrownBy(payment::markFailed)
            .isInstanceOf(IllegalStateException.class);
    }

    // ── validações de criação ─────────────────────────────────────────────────

    @Test
    void shouldThrowWhenOrderIdIsNull() {
        assertThatThrownBy(() ->
            Payment.create(null, USER_ID, new BigDecimal("199.80"), "BRL", INTENT_ID, CLIENT_SECRET))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenUserIdIsNull() {
        assertThatThrownBy(() ->
            Payment.create(ORDER_ID, null, new BigDecimal("199.80"), "BRL", INTENT_ID, CLIENT_SECRET))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenAmountIsNull() {
        assertThatThrownBy(() ->
            Payment.create(ORDER_ID, USER_ID, null, "BRL", INTENT_ID, CLIENT_SECRET))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenAmountIsNegative() {
        assertThatThrownBy(() ->
            Payment.create(ORDER_ID, USER_ID, new BigDecimal("-0.01"), "BRL", INTENT_ID, CLIENT_SECRET))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenStripePaymentIntentIdIsBlank() {
        assertThatThrownBy(() ->
            Payment.create(ORDER_ID, USER_ID, new BigDecimal("199.80"), "BRL", "", CLIENT_SECRET))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldThrowWhenClientSecretIsBlank() {
        assertThatThrownBy(() ->
            Payment.create(ORDER_ID, USER_ID, new BigDecimal("199.80"), "BRL", INTENT_ID, ""))
            .isInstanceOf(IllegalArgumentException.class);
    }

    // ── reconstituição ────────────────────────────────────────────────────────

    @Test
    void shouldReconstitutePaymentFromPersistence() {
        UUID id = UUID.randomUUID();
        java.time.Instant now = java.time.Instant.now();
        Payment payment = Payment.reconstitute(id, ORDER_ID, USER_ID,
            new BigDecimal("199.80"), "BRL", INTENT_ID, CLIENT_SECRET,
            PaymentStatus.SUCCEEDED, now, now);

        assertThat(payment.getId()).isEqualTo(id);
        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
    }
}
