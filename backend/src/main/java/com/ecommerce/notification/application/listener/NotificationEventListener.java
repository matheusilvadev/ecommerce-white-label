package com.ecommerce.notification.application.listener;

import com.ecommerce.notification.application.usecase.SendOrderCancelledEmailUseCase;
import com.ecommerce.notification.application.usecase.SendOrderPlacedEmailUseCase;
import com.ecommerce.notification.application.usecase.SendPaymentFailedEmailUseCase;
import com.ecommerce.notification.application.usecase.SendPaymentSucceededEmailUseCase;
import com.ecommerce.notification.application.usecase.SendVerificationEmailUseCase;
import com.ecommerce.order.application.event.OrderCancelledEvent;
import com.ecommerce.order.application.event.OrderPlacedEvent;
import com.ecommerce.payment.application.event.PaymentFailedEvent;
import com.ecommerce.payment.application.event.PaymentSucceededEvent;
import com.ecommerce.user.application.event.EmailVerificationRequestedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final SendVerificationEmailUseCase   sendVerificationEmail;
    private final SendOrderPlacedEmailUseCase    sendOrderPlacedEmail;
    private final SendOrderCancelledEmailUseCase sendOrderCancelledEmail;
    private final SendPaymentSucceededEmailUseCase sendPaymentSucceededEmail;
    private final SendPaymentFailedEmailUseCase  sendPaymentFailedEmail;

    @EventListener
    public void onEmailVerificationRequested(EmailVerificationRequestedEvent event) {
        sendVerificationEmail.execute(event.email(), event.token());
    }

    @EventListener
    public void onOrderPlaced(OrderPlacedEvent event) {
        sendOrderPlacedEmail.execute(event.orderId(), event.userId());
    }

    @EventListener
    public void onOrderCancelled(OrderCancelledEvent event) {
        sendOrderCancelledEmail.execute(event.orderId(), event.userId());
    }

    @EventListener
    public void onPaymentSucceeded(PaymentSucceededEvent event) {
        sendPaymentSucceededEmail.execute(event.orderId(), event.userId());
    }

    @EventListener
    public void onPaymentFailed(PaymentFailedEvent event) {
        sendPaymentFailedEmail.execute(event.orderId(), event.userId());
    }
}
