package com.ecommerce.storage.application.port;

import com.ecommerce.storage.application.dto.UploadResult;

import java.io.InputStream;

public interface StorageProvider {

    UploadResult upload(String key, String contentType, long sizeBytes, InputStream data);

    void delete(String key);
}
