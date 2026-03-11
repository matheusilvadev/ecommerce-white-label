package com.ecommerce.storage.application.usecase;

import com.ecommerce.storage.application.port.StorageProvider;
import org.springframework.stereotype.Service;

@Service
public class DeleteFileUseCase {

    private final StorageProvider storageProvider;

    public DeleteFileUseCase(StorageProvider storageProvider) {
        this.storageProvider = storageProvider;
    }

    public void execute(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("A chave do arquivo não pode ser nula ou vazia");
        }
        storageProvider.delete(key);
    }
}
