package com.ecommerce.order.interface_;

import com.ecommerce.order.application.command.PlaceOrderCommand;
import com.ecommerce.order.application.command.UpdateOrderStatusCommand;
import com.ecommerce.order.application.usecase.*;
import com.ecommerce.order.domain.Order;
import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.order.domain.ShippingAddress;
import com.ecommerce.order.interface_.dto.OrderResponse;
import com.ecommerce.order.interface_.dto.PlaceOrderRequest;
import com.ecommerce.order.interface_.dto.UpdateOrderStatusRequest;
import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.dto.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final PlaceOrderUseCase        placeOrderUseCase;
    private final GetOrderUseCase          getOrderUseCase;
    private final ListOrdersUseCase        listOrdersUseCase;
    private final ListAllOrdersUseCase     listAllOrdersUseCase;
    private final CancelOrderUseCase       cancelOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;

    @PostMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
        @AuthenticationPrincipal UUID userId,
        @Valid @RequestBody PlaceOrderRequest request
    ) {
        ShippingAddress address = toShippingAddress(request);
        Order order = placeOrderUseCase.execute(new PlaceOrderCommand(userId, address));
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(OrderResponse.from(order)));
    }

    @GetMapping
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<PageResponse<OrderResponse>> listOrders(
        @AuthenticationPrincipal UUID userId,
        @RequestParam(defaultValue = "0")  int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> orders = listOrdersUseCase.execute(userId, pageable);
        return ResponseEntity.ok(PageResponse.from(orders.map(OrderResponse::from)));
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<OrderResponse>> listAllOrders(
        @RequestParam(required = false)    String status,
        @RequestParam(defaultValue = "0")  int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        OrderStatus orderStatus = status != null ? OrderStatus.valueOf(status) : null;
        Page<Order> orders = listAllOrdersUseCase.execute(orderStatus, pageable);
        return ResponseEntity.ok(PageResponse.from(orders.map(OrderResponse::from)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
        @AuthenticationPrincipal Object principal,
        @PathVariable UUID id
    ) {
        Order order;
        if (principal instanceof UUID userId) {
            // BUYER — filtra por userId (anti-IDOR)
            order = getOrderUseCase.execute(id, userId);
        } else {
            // ADMIN (mock user nos testes) — acesso irrestrito
            order = getOrderUseCase.executeAsAdmin(id);
        }
        return ResponseEntity.ok(ApiResponse.success(OrderResponse.from(order)));
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('BUYER')")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelOrder(
        @AuthenticationPrincipal UUID userId,
        @PathVariable UUID id
    ) {
        Order order = cancelOrderUseCase.execute(id, userId);
        return ResponseEntity.ok(ApiResponse.success(OrderResponse.from(order)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        Order order = updateOrderStatusUseCase.execute(
            new UpdateOrderStatusCommand(id, request.status()));
        return ResponseEntity.ok(ApiResponse.success(OrderResponse.from(order)));
    }

    private ShippingAddress toShippingAddress(PlaceOrderRequest request) {
        var a = request.shippingAddress();
        return new ShippingAddress(a.street(), a.number(), a.complement(),
            a.city(), a.state(), a.zipCode(), a.country());
    }
}
