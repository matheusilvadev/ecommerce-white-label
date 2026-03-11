package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.command.PlaceOrderCommand;
import com.ecommerce.order.application.dto.CartItemSnapshot;
import com.ecommerce.order.application.event.OrderPlacedEvent;
import com.ecommerce.order.application.port.CartPort;
import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.application.port.StockPort;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaceOrderUseCase {

    private final OrderRepository        orderRepository;
    private final CartPort               cartPort;
    private final StockPort              stockPort;
    private final ApplicationEventPublisher eventPublisher;

    public Order execute(PlaceOrderCommand command) {
        List<CartItemSnapshot> cartItems = cartPort.getItems(command.userId());

        if (cartItems.isEmpty()) {
            throw new BusinessException("CART_EMPTY", "O carrinho está vazio");
        }

        List<OrderItem> orderItems = cartItems.stream()
            .map(i -> new OrderItem(i.productId(), i.productName(), i.unitPrice(), i.quantity()))
            .toList();

        // reserva estoque antes de salvar — se falhar, o pedido não é criado
        orderItems.forEach(item -> stockPort.reserveStock(item.productId(), item.quantity()));

        Order order = Order.place(command.userId(), orderItems, command.shippingAddress());
        Order saved = orderRepository.save(order);

        cartPort.clearCart(command.userId());
        eventPublisher.publishEvent(new OrderPlacedEvent(saved.getId(), saved.getUserId()));

        return saved;
    }
}
