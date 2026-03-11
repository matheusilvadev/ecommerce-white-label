package com.ecommerce.payment.application.usecase;

import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.payment.application.dto.OrderInfo;
import com.ecommerce.payment.application.dto.PaymentIntentResult;
import com.ecommerce.payment.application.port.OrderPort;
import com.ecommerce.payment.application.port.PaymentRepository;
import com.ecommerce.payment.application.port.StripeGateway;
import com.ecommerce.payment.domain.Payment;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CreatePaymentIntentUseCase {

    private final PaymentRepository paymentRepository;
    private final OrderPort         orderPort;
    private final StripeGateway     stripeGateway;

    @Transactional
    public Payment execute(UUID orderId, UUID userId) {
        OrderInfo order = orderPort.findByIdAndUserId(orderId, userId)
            .orElseThrow(() -> new NotFoundException("Pedido não encontrado"));

        if (order.status() != OrderStatus.PENDING) {
            throw new BusinessException("ORDER_NOT_PENDING",
                "O pedido deve estar no status PENDING para criar um pagamento. Status atual: " + order.status());
        }

        if (paymentRepository.existsByOrderId(orderId)) {
            throw new BusinessException("PAYMENT_ALREADY_EXISTS",
                "Já existe um pagamento para este pedido");
        }

        // valor calculado server-side a partir do pedido — nunca do cliente
        PaymentIntentResult result = stripeGateway.createPaymentIntent(
            order.total(), order.currency(), orderId, userId);

        Payment payment = Payment.create(orderId, userId, order.total(), order.currency(),
            result.stripePaymentIntentId(), result.clientSecret());

        return paymentRepository.save(payment);
    }
}
