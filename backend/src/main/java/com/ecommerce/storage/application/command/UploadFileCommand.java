package com.ecommerce.storage.application.command;

import java.io.InputStream;

public record UploadFileCommand(
    String originalFilename,
    String contentType,
    long sizeBytes,
    InputStream inputStream
) {
}
