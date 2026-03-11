package com.ecommerce.notification.application;

import com.ecommerce.notification.application.port.EmailSenderPort;
import com.ecommerce.notification.application.port.TemplateRendererPort;
import com.ecommerce.notification.application.usecase.SendVerificationEmailUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendVerificationEmailUseCaseTest {

    @Mock TemplateRendererPort templateRenderer;
    @Mock EmailSenderPort      emailSender;

    SendVerificationEmailUseCase useCase;

    private static final String BASE_URL = "http://localhost:3000";
    private static final String EMAIL    = "user@test.com";
    private static final String TOKEN    = "abc-token-123";

    @BeforeEach
    void setUp() {
        useCase = new SendVerificationEmailUseCase(templateRenderer, emailSender, BASE_URL);
    }

    @Test
    void shouldRenderVerificationEmailTemplate() {
        when(templateRenderer.render(any(), any())).thenReturn("<html/>");

        useCase.execute(EMAIL, TOKEN);

        verify(templateRenderer).render(eq("notification/verification-email"), any());
    }

    @Test
    void shouldPassVerificationUrlWithTokenToTemplate() {
        when(templateRenderer.render(any(), any())).thenReturn("<html/>");

        useCase.execute(EMAIL, TOKEN);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(templateRenderer).render(any(), captor.capture());
        assertThat(captor.getValue().get("verificationUrl"))
                .isEqualTo(BASE_URL + "/verify-email?token=" + TOKEN);
    }

    @Test
    void shouldSendEmailToProvidedAddress() {
        String html = "<html>verify</html>";
        when(templateRenderer.render(any(), any())).thenReturn(html);

        useCase.execute(EMAIL, TOKEN);

        verify(emailSender).send(eq(EMAIL), any(), eq(html));
    }

    @Test
    void shouldSendWithNonBlankSubject() {
        when(templateRenderer.render(any(), any())).thenReturn("<html/>");

        useCase.execute(EMAIL, TOKEN);

        ArgumentCaptor<String> subject = ArgumentCaptor.forClass(String.class);
        verify(emailSender).send(any(), subject.capture(), any());
        assertThat(subject.getValue()).isNotBlank();
    }
}
