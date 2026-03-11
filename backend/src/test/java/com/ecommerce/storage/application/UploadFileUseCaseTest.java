package com.ecommerce.storage.application;

import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.storage.application.command.UploadFileCommand;
import com.ecommerce.storage.application.dto.UploadResult;
import com.ecommerce.storage.application.port.StorageProvider;
import com.ecommerce.storage.application.usecase.UploadFileUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.InputStream;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UploadFileUseCaseTest {

    @Mock StorageProvider storageProvider;
    @InjectMocks UploadFileUseCase uploadFileUseCase;

    private static final UploadResult RESULT =
        new UploadResult("abc-123.jpg", "http://minio/uploads/abc-123.jpg");

    private UploadFileCommand command(String filename, String contentType, long sizeBytes) {
        return new UploadFileCommand(filename, contentType, sizeBytes, InputStream.nullInputStream());
    }

    // ── tipos aceitos ─────────────────────────────────────────────────────────

    @Test
    void shouldUploadJpegSuccessfully() {
        when(storageProvider.upload(any(), any(), anyLong(), any())).thenReturn(RESULT);

        var result = uploadFileUseCase.execute(command("photo.jpg", "image/jpeg", 1024L));

        assertThat(result.fileKey()).isNotBlank();
        assertThat(result.publicUrl()).isNotBlank();
    }

    @Test
    void shouldUploadPngSuccessfully() {
        when(storageProvider.upload(any(), any(), anyLong(), any())).thenReturn(RESULT);

        assertThatCode(() -> uploadFileUseCase.execute(command("image.png", "image/png", 1024L)))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldUploadWebpSuccessfully() {
        when(storageProvider.upload(any(), any(), anyLong(), any())).thenReturn(RESULT);

        assertThatCode(() -> uploadFileUseCase.execute(command("img.webp", "image/webp", 1024L)))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldUploadGifSuccessfully() {
        when(storageProvider.upload(any(), any(), anyLong(), any())).thenReturn(RESULT);

        assertThatCode(() -> uploadFileUseCase.execute(command("anim.gif", "image/gif", 1024L)))
            .doesNotThrowAnyException();
    }

    // ── delegate e retorno ────────────────────────────────────────────────────

    @Test
    void shouldCallProviderExactlyOnce() {
        when(storageProvider.upload(any(), any(), anyLong(), any())).thenReturn(RESULT);

        uploadFileUseCase.execute(command("photo.jpg", "image/jpeg", 512L));

        verify(storageProvider, times(1)).upload(any(), any(), anyLong(), any());
    }

    @Test
    void shouldReturnResultFromProvider() {
        var expected = new UploadResult("specific.png", "http://cdn/bucket/specific.png");
        when(storageProvider.upload(any(), any(), anyLong(), any())).thenReturn(expected);

        var result = uploadFileUseCase.execute(command("image.png", "image/png", 1024L));

        assertThat(result.fileKey()).isEqualTo("specific.png");
        assertThat(result.publicUrl()).isEqualTo("http://cdn/bucket/specific.png");
    }

    // ── rejeições por tipo ────────────────────────────────────────────────────

    @Test
    void shouldRejectTextPlainContentType() {
        assertThatThrownBy(() -> uploadFileUseCase.execute(command("doc.txt", "text/plain", 1024L)))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("tipo");

        verifyNoInteractions(storageProvider);
    }

    @Test
    void shouldRejectPdfContentType() {
        assertThatThrownBy(() -> uploadFileUseCase.execute(command("doc.pdf", "application/pdf", 1024L)))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(storageProvider);
    }

    @Test
    void shouldRejectNullContentType() {
        assertThatThrownBy(() -> uploadFileUseCase.execute(command("file", null, 1024L)))
            .isInstanceOf(BusinessException.class);

        verifyNoInteractions(storageProvider);
    }

    @Test
    void shouldUseCorrectErrorCodeForInvalidType() {
        var ex = catchThrowableOfType(
            () -> uploadFileUseCase.execute(command("doc.txt", "text/plain", 1024L)),
            BusinessException.class);

        assertThat(ex.getCode()).isEqualTo("INVALID_FILE_TYPE");
    }

    // ── rejeição por tamanho ──────────────────────────────────────────────────

    @Test
    void shouldRejectOversizedFile() {
        long overLimit = 10L * 1024 * 1024 + 1;

        assertThatThrownBy(() -> uploadFileUseCase.execute(command("big.jpg", "image/jpeg", overLimit)))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("grande");

        verifyNoInteractions(storageProvider);
    }

    @Test
    void shouldAcceptFileAtExactMaxSize() {
        long atLimit = 10L * 1024 * 1024;
        when(storageProvider.upload(any(), any(), anyLong(), any())).thenReturn(RESULT);

        assertThatCode(() -> uploadFileUseCase.execute(command("max.jpg", "image/jpeg", atLimit)))
            .doesNotThrowAnyException();
    }

    @Test
    void shouldUseCorrectErrorCodeForOversizedFile() {
        long overLimit = 10L * 1024 * 1024 + 1;

        var ex = catchThrowableOfType(
            () -> uploadFileUseCase.execute(command("big.jpg", "image/jpeg", overLimit)),
            BusinessException.class);

        assertThat(ex.getCode()).isEqualTo("FILE_TOO_LARGE");
    }
}
