package com.ecommerce.notification.application;

import com.ecommerce.notification.application.listener.NotificationEventListener;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {

    @Mock SendVerificationEmailUseCase   sendVerificationEmail;
    @Mock SendOrderPlacedEmailUseCase    sendOrderPlacedEmail;
    @Mock SendOrderCancelledEmailUseCase sendOrderCancelledEmail;
    @Mock SendPaymentSucceededEmailUseCase sendPaymentSucceededEmail;
    @Mock SendPaymentFailedEmailUseCase  sendPaymentFailedEmail;
    @InjectMocks NotificationEventListener listener;

    private static final UUID USER_ID    = UUID.randomUUID();
    private static final UUID ORDER_ID   = UUID.randomUUID();
    private static final UUID PAYMENT_ID = UUID.randomUUID();

    @Test
    void shouldDelegateEmailVerificationRequestedEvent() {
        var event = new EmailVerificationRequestedEvent(USER_ID, "user@test.com", "token123");

        listener.onEmailVerificationRequested(event);

        verify(sendVerificationEmail).execute("user@test.com", "token123");
    }

    @Test
    void shouldDelegateOrderPlacedEvent() {
        var event = new OrderPlacedEvent(ORDER_ID, USER_ID);

        listener.onOrderPlaced(event);

        verify(sendOrderPlacedEmail).execute(ORDER_ID, USER_ID);
    }

    @Test
    void shouldDelegateOrderCancelledEvent() {
        var event = new OrderCancelledEvent(ORDER_ID, USER_ID);

        listener.onOrderCancelled(event);

        verify(sendOrderCancelledEmail).execute(ORDER_ID, USER_ID);
    }

    @Test
    void shouldDelegatePaymentSucceededEvent() {
        var event = new PaymentSucceededEvent(PAYMENT_ID, ORDER_ID, USER_ID);

        listener.onPaymentSucceeded(event);

        verify(sendPaymentSucceededEmail).execute(ORDER_ID, USER_ID);
    }

    @Test
    void shouldDelegatePaymentFailedEvent() {
        var event = new PaymentFailedEvent(PAYMENT_ID, ORDER_ID, USER_ID);

        listener.onPaymentFailed(event);

        verify(sendPaymentFailedEmail).execute(ORDER_ID, USER_ID);
    }
}
