package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.domain.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListOrdersUseCase {

    private final OrderRepository orderRepository;

    public Page<Order> execute(UUID userId, Pageable pageable) {
        return orderRepository.findAllByUserId(userId, pageable);
    }
}
