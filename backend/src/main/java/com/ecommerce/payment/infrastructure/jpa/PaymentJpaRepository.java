package com.ecommerce.payment.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

interface PaymentJpaRepository extends JpaRepository<PaymentJpaEntity, UUID> {

    Optional<PaymentJpaEntity> findByStripePaymentIntentId(String stripePaymentIntentId);

    Optional<PaymentJpaEntity> findByOrderId(UUID orderId);

    boolean existsByOrderId(UUID orderId);
}
