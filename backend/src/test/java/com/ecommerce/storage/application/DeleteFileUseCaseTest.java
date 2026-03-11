package com.ecommerce.storage.application;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.storage.application.port.StorageProvider;
import com.ecommerce.storage.application.usecase.DeleteFileUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteFileUseCaseTest {

    @Mock StorageProvider storageProvider;
    @InjectMocks DeleteFileUseCase deleteFileUseCase;

    @Test
    void shouldDeleteSuccessfully() {
        assertThatCode(() -> deleteFileUseCase.execute("uuid-abc.jpg"))
            .doesNotThrowAnyException();

        verify(storageProvider).delete("uuid-abc.jpg");
    }

    @Test
    void shouldCallProviderWithCorrectKey() {
        deleteFileUseCase.execute("my-image-uuid.png");

        verify(storageProvider).delete("my-image-uuid.png");
    }

    @Test
    void shouldThrowWhenKeyIsNull() {
        assertThatThrownBy(() -> deleteFileUseCase.execute(null))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(storageProvider);
    }

    @Test
    void shouldThrowWhenKeyIsBlank() {
        assertThatThrownBy(() -> deleteFileUseCase.execute("   "))
            .isInstanceOf(IllegalArgumentException.class);

        verifyNoInteractions(storageProvider);
    }

    @Test
    void shouldPropagateNotFoundFromProvider() {
        doThrow(new NotFoundException("Arquivo não encontrado: xyz.jpg"))
            .when(storageProvider).delete("xyz.jpg");

        assertThatThrownBy(() -> deleteFileUseCase.execute("xyz.jpg"))
            .isInstanceOf(NotFoundException.class);
    }
}
