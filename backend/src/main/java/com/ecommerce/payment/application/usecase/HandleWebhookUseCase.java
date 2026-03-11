package com.ecommerce.payment.application.usecase;

import com.ecommerce.payment.application.dto.StripeWebhookEvent;
import com.ecommerce.payment.application.event.PaymentFailedEvent;
import com.ecommerce.payment.application.event.PaymentSucceededEvent;
import com.ecommerce.payment.application.port.IdempotencyPort;
import com.ecommerce.payment.application.port.OrderPort;
import com.ecommerce.payment.application.port.PaymentRepository;
import com.ecommerce.payment.application.port.StripeGateway;
import com.ecommerce.payment.domain.Payment;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HandleWebhookUseCase {

    private final PaymentRepository       paymentRepository;
    private final OrderPort               orderPort;
    private final StripeGateway           stripeGateway;
    private final IdempotencyPort         idempotencyPort;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void execute(String rawPayload, String stripeSignature) {
        // valida assinatura ANTES de qualquer processamento
        StripeWebhookEvent event = stripeGateway.parseWebhookEvent(rawPayload, stripeSignature);

        if (idempotencyPort.isAlreadyProcessed(event.eventId())) {
            return;
        }

        switch (event.type()) {
            case "payment_intent.succeeded"      -> handleSucceeded(event);
            case "payment_intent.payment_failed" -> handleFailed(event);
            default -> { /* evento ignorado */ }
        }

        idempotencyPort.markAsProcessed(event.eventId());
    }

    private void handleSucceeded(StripeWebhookEvent event) {
        Payment payment = findPayment(event.paymentIntentId());
        payment.markSucceeded();
        paymentRepository.save(payment);
        orderPort.markOrderAsPaid(payment.getOrderId());
        eventPublisher.publishEvent(new PaymentSucceededEvent(
            payment.getId(), payment.getOrderId(), payment.getUserId()));
    }

    private void handleFailed(StripeWebhookEvent event) {
        Payment payment = findPayment(event.paymentIntentId());
        payment.markFailed();
        paymentRepository.save(payment);
        eventPublisher.publishEvent(new PaymentFailedEvent(
            payment.getId(), payment.getOrderId(), payment.getUserId()));
    }

    private Payment findPayment(String paymentIntentId) {
        return paymentRepository.findByStripePaymentIntentId(paymentIntentId)
            .orElseThrow(() -> new NotFoundException(
                "Pagamento não encontrado para o PaymentIntent: " + paymentIntentId));
    }
}
