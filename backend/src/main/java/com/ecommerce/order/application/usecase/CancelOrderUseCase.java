package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.event.OrderCancelledEvent;
import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.application.port.StockPort;
import com.ecommerce.order.domain.Order;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CancelOrderUseCase {

    private final OrderRepository        orderRepository;
    private final StockPort              stockPort;
    private final ApplicationEventPublisher eventPublisher;

    public Order execute(UUID orderId, UUID userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
            .orElseThrow(() -> new NotFoundException("Pedido não encontrado: " + orderId));

        try {
            order.cancel();
        } catch (IllegalStateException e) {
            throw new BusinessException("ORDER_CANNOT_BE_CANCELLED", e.getMessage());
        }

        order.getItems().forEach(item -> stockPort.releaseStock(item.productId(), item.quantity()));

        Order saved = orderRepository.save(order);
        eventPublisher.publishEvent(new OrderCancelledEvent(saved.getId(), saved.getUserId()));

        return saved;
    }
}
