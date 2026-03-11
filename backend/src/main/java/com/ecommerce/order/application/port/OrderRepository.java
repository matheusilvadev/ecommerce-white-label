package com.ecommerce.order.application.port;

import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(UUID id);
    Optional<Order> findByIdAndUserId(UUID id, UUID userId);
    Page<Order> findAllByUserId(UUID userId, Pageable pageable);
    Page<Order> findAll(Pageable pageable);
    Page<Order> findAllByStatus(OrderStatus status, Pageable pageable);
}
