package com.ecommerce.payment.interface_;

import com.ecommerce.payment.application.usecase.HandleWebhookUseCase;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class WebhookController {

    private final HandleWebhookUseCase handleWebhookUseCase;

    @PostMapping("/webhook")
    ResponseEntity<Void> handleWebhook(
            @RequestHeader(value = "Stripe-Signature", required = false) String stripeSignature,
            @RequestBody String rawPayload) {

        if (stripeSignature == null || stripeSignature.isBlank()) {
            throw new BusinessException("MISSING_SIGNATURE",
                "Header Stripe-Signature é obrigatório", HttpStatus.BAD_REQUEST);
        }

        handleWebhookUseCase.execute(rawPayload, stripeSignature);
        return ResponseEntity.ok().build();
    }
}
