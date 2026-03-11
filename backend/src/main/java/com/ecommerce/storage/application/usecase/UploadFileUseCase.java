package com.ecommerce.storage.application.usecase;

import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.storage.application.command.UploadFileCommand;
import com.ecommerce.storage.application.dto.UploadResult;
import com.ecommerce.storage.application.port.StorageProvider;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class UploadFileUseCase {

    private static final Set<String> ALLOWED_TYPES = Set.of(
        "image/jpeg", "image/png", "image/webp", "image/gif"
    );
    private static final long MAX_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB

    private final StorageProvider storageProvider;

    public UploadFileUseCase(StorageProvider storageProvider) {
        this.storageProvider = storageProvider;
    }

    public UploadResult execute(UploadFileCommand command) {
        if (command.contentType() == null || !ALLOWED_TYPES.contains(command.contentType())) {
            throw new BusinessException(
                "INVALID_FILE_TYPE",
                "tipo de arquivo não permitido. Tipos aceitos: " + ALLOWED_TYPES,
                HttpStatus.UNPROCESSABLE_ENTITY
            );
        }

        if (command.sizeBytes() > MAX_SIZE_BYTES) {
            throw new BusinessException(
                "FILE_TOO_LARGE",
                "Arquivo muito grande. Tamanho máximo permitido: 10 MB",
                HttpStatus.UNPROCESSABLE_ENTITY
            );
        }

        String extension = extractExtension(command.originalFilename());
        String key = UUID.randomUUID() + extension;

        return storageProvider.upload(key, command.contentType(), command.sizeBytes(), command.inputStream());
    }

    private String extractExtension(String filename) {
        if (filename == null) return "";
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : "";
    }
}
