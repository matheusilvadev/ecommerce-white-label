package com.ecommerce.report.interface_.dto;

import com.ecommerce.report.application.dto.OrdersByStatusResult;

public record OrdersByStatusResponse(String status, long count) {

    public static OrdersByStatusResponse from(OrdersByStatusResult result) {
        return new OrdersByStatusResponse(result.status(), result.count());
    }
}
