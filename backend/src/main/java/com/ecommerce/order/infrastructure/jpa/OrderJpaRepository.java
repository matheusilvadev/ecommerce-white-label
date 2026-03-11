package com.ecommerce.order.infrastructure.jpa;

import com.ecommerce.order.domain.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface OrderJpaRepository extends JpaRepository<OrderJpaEntity, UUID> {
    Optional<OrderJpaEntity> findByIdAndUserId(UUID id, UUID userId);
    Page<OrderJpaEntity> findAllByUserId(UUID userId, Pageable pageable);
    Page<OrderJpaEntity> findAllByStatus(OrderStatus status, Pageable pageable);
}
