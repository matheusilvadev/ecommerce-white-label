package com.ecommerce.order.infrastructure.jpa;

import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository jpaRepository;

    @Override
    public Order save(Order order) {
        return jpaRepository.save(OrderJpaEntity.fromDomain(order)).toDomain();
    }

    @Override
    public Optional<Order> findById(UUID id) {
        return jpaRepository.findById(id).map(OrderJpaEntity::toDomain);
    }

    @Override
    public Optional<Order> findByIdAndUserId(UUID id, UUID userId) {
        return jpaRepository.findByIdAndUserId(id, userId).map(OrderJpaEntity::toDomain);
    }

    @Override
    public Page<Order> findAllByUserId(UUID userId, Pageable pageable) {
        return jpaRepository.findAllByUserId(userId, pageable).map(OrderJpaEntity::toDomain);
    }

    @Override
    public Page<Order> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable).map(OrderJpaEntity::toDomain);
    }

    @Override
    public Page<Order> findAllByStatus(OrderStatus status, Pageable pageable) {
        return jpaRepository.findAllByStatus(status, pageable).map(OrderJpaEntity::toDomain);
    }
}
