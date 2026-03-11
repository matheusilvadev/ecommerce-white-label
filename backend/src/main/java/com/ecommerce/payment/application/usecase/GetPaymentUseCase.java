package com.ecommerce.payment.application.usecase;

import com.ecommerce.payment.application.port.PaymentRepository;
import com.ecommerce.payment.domain.Payment;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetPaymentUseCase {

    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public Payment execute(UUID orderId) {
        return paymentRepository.findByOrderId(orderId)
            .orElseThrow(() -> new NotFoundException("Pagamento não encontrado para o pedido: " + orderId));
    }
}
