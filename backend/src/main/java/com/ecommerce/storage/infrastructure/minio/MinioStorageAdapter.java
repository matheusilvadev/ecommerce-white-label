package com.ecommerce.storage.infrastructure.minio;

import com.ecommerce.shared.exception.NotFoundException;
import com.ecommerce.storage.application.dto.UploadResult;
import com.ecommerce.storage.application.port.StorageProvider;
import io.minio.*;
import io.minio.errors.ErrorResponseException;

import java.io.InputStream;

class MinioStorageAdapter implements StorageProvider {

    private final MinioClient client;
    private final String bucket;
    private final String endpoint;

    MinioStorageAdapter(MinioClient client, String bucket, String endpoint) {
        this.client  = client;
        this.bucket  = bucket;
        this.endpoint = endpoint;
    }

    @Override
    public UploadResult upload(String key, String contentType, long sizeBytes, InputStream data) {
        try {
            client.putObject(PutObjectArgs.builder()
                .bucket(bucket)
                .object(key)
                .stream(data, sizeBytes, -1)
                .contentType(contentType)
                .build());

            String publicUrl = endpoint + "/" + bucket + "/" + key;
            return new UploadResult(key, publicUrl);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao fazer upload para o MinIO: " + key, e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            // verifica existência primeiro
            client.statObject(StatObjectArgs.builder().bucket(bucket).object(key).build());

            client.removeObject(RemoveObjectArgs.builder()
                .bucket(bucket)
                .object(key)
                .build());
        } catch (ErrorResponseException e) {
            if ("NoSuchKey".equals(e.errorResponse().code())) {
                throw new NotFoundException("Arquivo não encontrado: " + key);
            }
            throw new IllegalStateException("Falha ao deletar objeto do MinIO: " + key, e);
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao deletar objeto do MinIO: " + key, e);
        }
    }
}
