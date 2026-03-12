package com.ecommerce.payment.interface_;

import com.ecommerce.payment.application.usecase.CreatePaymentIntentUseCase;
import com.ecommerce.payment.application.usecase.GetPaymentUseCase;
import com.ecommerce.payment.interface_.dto.PaymentResponse;
import com.ecommerce.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final CreatePaymentIntentUseCase createPaymentIntentUseCase;
    private final GetPaymentUseCase          getPaymentUseCase;

    @PostMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('BUYER')")
    ResponseEntity<ApiResponse<PaymentResponse>> createPaymentIntent(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal UUID userId) {

        var payment = createPaymentIntentUseCase.execute(orderId, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(PaymentResponse.from(payment)));
    }

    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('BUYER')")
    ResponseEntity<ApiResponse<PaymentResponse>> getPayment(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal UUID userId) {

        var payment = getPaymentUseCase.execute(orderId);
        return ResponseEntity.ok(ApiResponse.success(PaymentResponse.from(payment)));
    }
}
