package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.domain.Order;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GetOrderUseCase {

    private final OrderRepository orderRepository;

    /** Para BUYER — filtra por userId (anti-IDOR). */
    public Order execute(UUID orderId, UUID userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
            .orElseThrow(() -> new NotFoundException("Pedido não encontrado: " + orderId));
    }

    /** Para ADMIN — sem restrição de userId. */
    public Order executeAsAdmin(UUID orderId) {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new NotFoundException("Pedido não encontrado: " + orderId));
    }
}
