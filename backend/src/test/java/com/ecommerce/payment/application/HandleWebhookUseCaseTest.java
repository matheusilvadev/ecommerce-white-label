package com.ecommerce.payment.application;

import com.ecommerce.payment.application.dto.StripeWebhookEvent;
import com.ecommerce.payment.application.event.PaymentFailedEvent;
import com.ecommerce.payment.application.event.PaymentSucceededEvent;
import com.ecommerce.payment.application.port.IdempotencyPort;
import com.ecommerce.payment.application.port.OrderPort;
import com.ecommerce.payment.application.port.PaymentRepository;
import com.ecommerce.payment.application.port.StripeGateway;
import com.ecommerce.payment.application.usecase.HandleWebhookUseCase;
import com.ecommerce.payment.domain.Payment;
import com.ecommerce.payment.domain.PaymentStatus;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HandleWebhookUseCaseTest {

    @Mock PaymentRepository       paymentRepository;
    @Mock OrderPort               orderPort;
    @Mock StripeGateway           stripeGateway;
    @Mock IdempotencyPort         idempotencyPort;
    @Mock ApplicationEventPublisher eventPublisher;
    @InjectMocks HandleWebhookUseCase handleWebhookUseCase;

    private static final UUID   ORDER_ID  = UUID.randomUUID();
    private static final UUID   USER_ID   = UUID.randomUUID();
    private static final String INTENT_ID = "pi_test_123";
    private static final String EVENT_ID  = "evt_test_456";

    private Payment pendingPayment() {
        return Payment.create(ORDER_ID, USER_ID, new BigDecimal("199.80"), "BRL", INTENT_ID, "secret");
    }

    private StripeWebhookEvent succeededEvent() {
        return new StripeWebhookEvent(EVENT_ID, "payment_intent.succeeded", INTENT_ID,
            new BigDecimal("199.80"), "BRL");
    }

    private StripeWebhookEvent failedEvent() {
        return new StripeWebhookEvent(EVENT_ID, "payment_intent.payment_failed", INTENT_ID,
            BigDecimal.ZERO, "BRL");
    }

    // ── payment_intent.succeeded ──────────────────────────────────────────────

    @Test
    void shouldMarkPaymentSucceededOnSucceededEvent() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(succeededEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.of(pendingPayment()));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handleWebhookUseCase.execute("payload", "sig");

        verify(paymentRepository).save(argThat(p -> p.getStatus() == PaymentStatus.SUCCEEDED));
    }

    @Test
    void shouldMarkOrderAsPaidOnSucceededEvent() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(succeededEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.of(pendingPayment()));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handleWebhookUseCase.execute("payload", "sig");

        verify(orderPort).markOrderAsPaid(ORDER_ID);
    }

    @Test
    void shouldPublishPaymentSucceededEvent() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(succeededEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.of(pendingPayment()));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handleWebhookUseCase.execute("payload", "sig");

        verify(eventPublisher).publishEvent(any(PaymentSucceededEvent.class));
    }

    // ── payment_intent.payment_failed ─────────────────────────────────────────

    @Test
    void shouldMarkPaymentFailedOnFailedEvent() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(failedEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.of(pendingPayment()));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handleWebhookUseCase.execute("payload", "sig");

        verify(paymentRepository).save(argThat(p -> p.getStatus() == PaymentStatus.FAILED));
    }

    @Test
    void shouldNotMarkOrderAsPaidOnFailedEvent() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(failedEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.of(pendingPayment()));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handleWebhookUseCase.execute("payload", "sig");

        verify(orderPort, never()).markOrderAsPaid(any());
    }

    @Test
    void shouldPublishPaymentFailedEvent() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(failedEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.of(pendingPayment()));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handleWebhookUseCase.execute("payload", "sig");

        verify(eventPublisher).publishEvent(any(PaymentFailedEvent.class));
    }

    // ── idempotência ──────────────────────────────────────────────────────────

    @Test
    void shouldBeIdempotentForDuplicateEvents() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(succeededEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(true);

        handleWebhookUseCase.execute("payload", "sig");

        verifyNoInteractions(paymentRepository, orderPort, eventPublisher);
    }

    @Test
    void shouldMarkEventAsProcessedAfterHandling() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(succeededEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.of(pendingPayment()));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        handleWebhookUseCase.execute("payload", "sig");

        verify(idempotencyPort).markAsProcessed(EVENT_ID);
    }

    @Test
    void shouldMarkEventAsProcessedEvenForUnknownEventType() {
        StripeWebhookEvent unknown = new StripeWebhookEvent(EVENT_ID, "customer.created", INTENT_ID, BigDecimal.ZERO, "BRL");
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(unknown);
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);

        handleWebhookUseCase.execute("payload", "sig");

        verify(idempotencyPort).markAsProcessed(EVENT_ID);
        verifyNoInteractions(paymentRepository, orderPort, eventPublisher);
    }

    // ── segurança ─────────────────────────────────────────────────────────────

    @Test
    void shouldThrowOnInvalidWebhookSignature() {
        when(stripeGateway.parseWebhookEvent("payload", "bad_sig"))
            .thenThrow(new BusinessException("INVALID_SIGNATURE", "Assinatura inválida"));

        assertThatThrownBy(() -> handleWebhookUseCase.execute("payload", "bad_sig"))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(paymentRepository, orderPort, idempotencyPort, eventPublisher);
    }

    @Test
    void shouldThrowNotFoundWhenPaymentIntentNotFound() {
        when(stripeGateway.parseWebhookEvent("payload", "sig")).thenReturn(succeededEvent());
        when(idempotencyPort.isAlreadyProcessed(EVENT_ID)).thenReturn(false);
        when(paymentRepository.findByStripePaymentIntentId(INTENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handleWebhookUseCase.execute("payload", "sig"))
            .isInstanceOf(NotFoundException.class);
    }
}
