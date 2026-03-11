package com.ecommerce.order.application.usecase;

import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ListAllOrdersUseCase {

    private final OrderRepository orderRepository;

    @Transactional(readOnly = true)
    public Page<Order> execute(OrderStatus status, Pageable pageable) {
        if (status != null) {
            return orderRepository.findAllByStatus(status, pageable);
        }
        return orderRepository.findAll(pageable);
    }
}
