package com.ecommerce.notification.application;

import com.ecommerce.notification.application.port.EmailSenderPort;
import com.ecommerce.notification.application.port.TemplateRendererPort;
import com.ecommerce.notification.application.port.UserEmailPort;
import com.ecommerce.notification.application.usecase.SendPaymentSucceededEmailUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendPaymentSucceededEmailUseCaseTest {

    @Mock UserEmailPort        userEmail;
    @Mock TemplateRendererPort templateRenderer;
    @Mock EmailSenderPort      emailSender;
    @InjectMocks SendPaymentSucceededEmailUseCase useCase;

    private static final UUID   ORDER_ID = UUID.randomUUID();
    private static final UUID   USER_ID  = UUID.randomUUID();
    private static final String EMAIL    = "buyer@test.com";

    @Test
    void shouldLookUpUserEmailByUserId() {
        when(userEmail.getEmailByUserId(USER_ID)).thenReturn(EMAIL);
        when(templateRenderer.render(any(), any())).thenReturn("<html/>");

        useCase.execute(ORDER_ID, USER_ID);

        verify(userEmail).getEmailByUserId(USER_ID);
    }

    @Test
    void shouldRenderPaymentSucceededTemplate() {
        when(userEmail.getEmailByUserId(USER_ID)).thenReturn(EMAIL);
        when(templateRenderer.render(any(), any())).thenReturn("<html/>");

        useCase.execute(ORDER_ID, USER_ID);

        verify(templateRenderer).render(eq("notification/payment-succeeded"), any());
    }

    @Test
    void shouldSendEmailToLookedUpAddress() {
        String html = "<html>payment ok</html>";
        when(userEmail.getEmailByUserId(USER_ID)).thenReturn(EMAIL);
        when(templateRenderer.render(any(), any())).thenReturn(html);

        useCase.execute(ORDER_ID, USER_ID);

        verify(emailSender).send(eq(EMAIL), any(), eq(html));
    }
}
