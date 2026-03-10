package com.ecommerce.shared.dto;

import lombok.Getter;

@Getter
public class ApiResponse<T> {

    private final T data;
    private final String message;

    private ApiResponse(T data, String message) {
        this.data = data;
        this.message = message;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null);
    }

    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(data, message);
    }

    public static ApiResponse<Void> ok(String message) {
        return new ApiResponse<>(null, message);
    }
}
