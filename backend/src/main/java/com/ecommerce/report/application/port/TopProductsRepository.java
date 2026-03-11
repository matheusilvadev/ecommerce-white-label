package com.ecommerce.report.application.port;

import com.ecommerce.report.application.dto.TopProductResult;

import java.util.List;

public interface TopProductsRepository {
    List<TopProductResult> getTopProducts(int limit);
}
