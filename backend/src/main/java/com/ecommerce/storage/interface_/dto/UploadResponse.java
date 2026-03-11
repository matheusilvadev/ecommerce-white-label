package com.ecommerce.storage.interface_.dto;

import com.ecommerce.storage.application.dto.UploadResult;

public record UploadResponse(String fileKey, String publicUrl) {

    public static UploadResponse from(UploadResult result) {
        return new UploadResponse(result.fileKey(), result.publicUrl());
    }
}
