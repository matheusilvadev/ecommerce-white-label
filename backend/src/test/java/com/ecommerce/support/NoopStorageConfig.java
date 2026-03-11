package com.ecommerce.support;

import com.ecommerce.storage.application.dto.UploadResult;
import com.ecommerce.storage.application.port.StorageProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.io.InputStream;

/**
 * Fornece um StorageProvider no-op para testes de integração que não iniciam MinIO.
 * Ativado automaticamente quando nenhum StorageProvider real está presente no contexto.
 */
@TestConfiguration
public class NoopStorageConfig {

    @Bean
    @ConditionalOnMissingBean(StorageProvider.class)
    StorageProvider noopStorageProvider() {
        return new StorageProvider() {
            @Override
            public UploadResult upload(String key, String contentType, long sizeBytes, InputStream data) {
                return new UploadResult(key, "http://noop/" + key);
            }

            @Override
            public void delete(String key) {
                // no-op
            }
        };
    }
}
