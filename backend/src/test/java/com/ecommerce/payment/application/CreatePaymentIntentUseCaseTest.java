package com.ecommerce.payment.application;

import com.ecommerce.order.domain.OrderStatus;
import com.ecommerce.payment.application.dto.OrderInfo;
import com.ecommerce.payment.application.dto.PaymentIntentResult;
import com.ecommerce.payment.application.port.OrderPort;
import com.ecommerce.payment.application.port.PaymentRepository;
import com.ecommerce.payment.application.port.StripeGateway;
import com.ecommerce.payment.application.usecase.CreatePaymentIntentUseCase;
import com.ecommerce.payment.domain.Payment;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreatePaymentIntentUseCaseTest {

    @Mock PaymentRepository paymentRepository;
    @Mock OrderPort         orderPort;
    @Mock StripeGateway     stripeGateway;
    @InjectMocks CreatePaymentIntentUseCase createPaymentIntentUseCase;

    private static final UUID ORDER_ID = UUID.randomUUID();
    private static final UUID USER_ID  = UUID.randomUUID();

    private OrderInfo pendingOrderInfo() {
        return new OrderInfo(ORDER_ID, USER_ID, new BigDecimal("199.80"), "BRL", OrderStatus.PENDING);
    }

    private void setupStripeSuccess() {
        when(stripeGateway.createPaymentIntent(any(), any(), any(), any()))
            .thenReturn(new PaymentIntentResult("pi_123", "pi_123_secret"));
    }

    @Test
    void shouldCreatePaymentSuccessfully() {
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.of(pendingOrderInfo()));
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        setupStripeSuccess();
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Payment result = createPaymentIntentUseCase.execute(ORDER_ID, USER_ID);

        assertThat(result.getClientSecret()).isEqualTo("pi_123_secret");
        assertThat(result.getOrderId()).isEqualTo(ORDER_ID);
        assertThat(result.getUserId()).isEqualTo(USER_ID);
    }

    @Test
    void shouldUseAmountFromOrderServerSide() {
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.of(pendingOrderInfo()));
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        setupStripeSuccess();
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        createPaymentIntentUseCase.execute(ORDER_ID, USER_ID);

        // valor DEVE vir do pedido no servidor, não do cliente
        verify(stripeGateway).createPaymentIntent(
            new BigDecimal("199.80"), "BRL", ORDER_ID, USER_ID);
    }

    @Test
    void shouldThrowNotFoundWhenOrderDoesNotBelongToUser() {
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> createPaymentIntentUseCase.execute(ORDER_ID, USER_ID))
            .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(stripeGateway, paymentRepository);
    }

    @Test
    void shouldThrowWhenOrderIsNotPending() {
        OrderInfo paidOrder = new OrderInfo(ORDER_ID, USER_ID, new BigDecimal("199.80"), "BRL", OrderStatus.PAID);
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.of(paidOrder));

        assertThatThrownBy(() -> createPaymentIntentUseCase.execute(ORDER_ID, USER_ID))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("PENDING");

        verifyNoInteractions(stripeGateway, paymentRepository);
    }

    @Test
    void shouldThrowWhenPaymentAlreadyExistsForOrder() {
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.of(pendingOrderInfo()));
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(true);

        assertThatThrownBy(() -> createPaymentIntentUseCase.execute(ORDER_ID, USER_ID))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(stripeGateway);
    }

    @Test
    void shouldSavePaymentAfterStripeCall() {
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.of(pendingOrderInfo()));
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        setupStripeSuccess();
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        createPaymentIntentUseCase.execute(ORDER_ID, USER_ID);

        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void shouldNotSavePaymentWhenStripeCallFails() {
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.of(pendingOrderInfo()));
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(stripeGateway.createPaymentIntent(any(), any(), any(), any()))
            .thenThrow(new RuntimeException("Stripe indisponível"));

        assertThatThrownBy(() -> createPaymentIntentUseCase.execute(ORDER_ID, USER_ID))
            .isInstanceOf(RuntimeException.class);

        verify(paymentRepository, never()).save(any());
    }

    @Test
    void savedPaymentShouldHaveCorrectStripeIntentId() {
        when(orderPort.findByIdAndUserId(ORDER_ID, USER_ID)).thenReturn(Optional.of(pendingOrderInfo()));
        when(paymentRepository.existsByOrderId(ORDER_ID)).thenReturn(false);
        when(stripeGateway.createPaymentIntent(any(), any(), any(), any()))
            .thenReturn(new PaymentIntentResult("pi_unique_123", "pi_unique_123_secret"));
        when(paymentRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Payment result = createPaymentIntentUseCase.execute(ORDER_ID, USER_ID);

        assertThat(result.getStripePaymentIntentId()).isEqualTo("pi_unique_123");
    }
}
