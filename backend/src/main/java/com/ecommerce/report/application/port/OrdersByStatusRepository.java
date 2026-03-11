package com.ecommerce.report.application.port;

import com.ecommerce.report.application.dto.OrdersByStatusResult;

import java.util.List;

public interface OrdersByStatusRepository {
    List<OrdersByStatusResult> getOrdersByStatus();
}
