package com.ecommerce.order.application;

import com.ecommerce.order.application.port.OrderRepository;
import com.ecommerce.order.application.usecase.ListOrdersUseCase;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderItem;
import com.ecommerce.order.domain.ShippingAddress;
import org.springframework.data.domain.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListOrdersUseCaseTest {

    @Mock OrderRepository orderRepository;
    @InjectMocks ListOrdersUseCase listOrdersUseCase;

    private static final UUID USER_ID = UUID.randomUUID();

    private Order anyOrder() {
        return Order.place(USER_ID,
            List.of(new OrderItem(UUID.randomUUID(), "Notebook", new BigDecimal("99.90"), 1)),
            new ShippingAddress("Rua A", "1", null, "SP", "SP", "01310-100", "BR"));
    }

    @Test
    void shouldReturnPagedOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        List<Order> orders = List.of(anyOrder(), anyOrder());
        when(orderRepository.findAllByUserId(eq(USER_ID), any()))
            .thenReturn(new PageImpl<>(orders, pageable, 2));

        Page<Order> result = listOrdersUseCase.execute(USER_ID, pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    void shouldReturnEmptyPageWhenNoOrders() {
        Pageable pageable = PageRequest.of(0, 10);
        when(orderRepository.findAllByUserId(eq(USER_ID), any()))
            .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        Page<Order> result = listOrdersUseCase.execute(USER_ID, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @Test
    void shouldAlwaysFilterByUserId() {
        Pageable pageable = PageRequest.of(0, 10);
        when(orderRepository.findAllByUserId(eq(USER_ID), any()))
            .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        listOrdersUseCase.execute(USER_ID, pageable);

        verify(orderRepository).findAllByUserId(eq(USER_ID), any());
    }

    @Test
    void shouldRespectPaginationParameters() {
        Pageable pageable = PageRequest.of(1, 5);
        when(orderRepository.findAllByUserId(eq(USER_ID), eq(pageable)))
            .thenReturn(new PageImpl<>(List.of(), pageable, 0));

        listOrdersUseCase.execute(USER_ID, pageable);

        verify(orderRepository).findAllByUserId(USER_ID, pageable);
    }
}
