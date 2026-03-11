package com.ecommerce.storage.infrastructure.minio;

import com.ecommerce.storage.application.port.StorageProvider;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(name = "minio.endpoint")
@EnableConfigurationProperties(MinioProperties.class)
public class MinioConfig {

    @Bean
    MinioClient minioClient(MinioProperties props) {
        return MinioClient.builder()
            .endpoint(props.endpoint())
            .credentials(props.accessKey(), props.secretKey())
            .build();
    }

    @Bean
    StorageProvider minioStorageAdapter(MinioClient client, MinioProperties props) {
        ensureBucketExists(client, props.bucket());
        return new MinioStorageAdapter(client, props.bucket(), props.endpoint());
    }

    private void ensureBucketExists(MinioClient client, String bucket) {
        try {
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao garantir existência do bucket MinIO: " + bucket, e);
        }
    }
}
