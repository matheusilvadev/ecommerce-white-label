package com.ecommerce.payment.infrastructure.order;

import com.ecommerce.order.application.command.UpdateOrderStatusCommand;
import com.ecommerce.order.application.usecase.GetOrderUseCase;
import com.ecommerce.order.application.usecase.UpdateOrderStatusUseCase;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.payment.application.dto.OrderInfo;
import com.ecommerce.payment.application.port.OrderPort;
import com.ecommerce.shared.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class OrderAdapter implements OrderPort {

    private final GetOrderUseCase         getOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;

    @Override
    public Optional<OrderInfo> findByIdAndUserId(UUID orderId, UUID userId) {
        try {
            Order order = getOrderUseCase.execute(orderId, userId);
            return Optional.of(new OrderInfo(
                order.getId(), order.getUserId(), order.getTotal(), "BRL", order.getStatus()));
        } catch (NotFoundException e) {
            return Optional.empty();
        }
    }

    @Override
    public void markOrderAsPaid(UUID orderId) {
        updateOrderStatusUseCase.execute(new UpdateOrderStatusCommand(orderId, OrderStatus.PAID));
    }
}
