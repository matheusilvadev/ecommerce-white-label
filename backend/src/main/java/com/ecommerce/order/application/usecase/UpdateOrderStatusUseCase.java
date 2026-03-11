package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.command.UpdateOrderStatusCommand;
import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UpdateOrderStatusUseCase {

    private final OrderRepository orderRepository;

    public Order execute(UpdateOrderStatusCommand command) {
        if (command.newStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("INVALID_STATUS_TRANSITION",
                "Use o endpoint de cancelamento para cancelar pedidos");
        }

        Order order = orderRepository.findById(command.orderId())
            .orElseThrow(() -> new NotFoundException("Pedido não encontrado: " + command.orderId()));

        try {
            order.advanceStatus(command.newStatus());
        } catch (IllegalStateException e) {
            throw new BusinessException("INVALID_STATUS_TRANSITION", e.getMessage());
        }

        return orderRepository.save(order);
    }
}
