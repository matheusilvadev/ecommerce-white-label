package com.ecommerce.report.interface_;

import com.ecommerce.report.application.query.SalesReportQuery;
import com.ecommerce.report.application.usecase.GetOrdersByStatusUseCase;
import com.ecommerce.report.application.usecase.GetSalesReportUseCase;
import com.ecommerce.report.application.usecase.GetTopProductsUseCase;
import com.ecommerce.report.interface_.dto.OrdersByStatusResponse;
import com.ecommerce.report.interface_.dto.SalesReportResponse;
import com.ecommerce.report.interface_.dto.TopProductResponse;
import com.ecommerce.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final GetSalesReportUseCase    getSalesReport;
    private final GetTopProductsUseCase    getTopProducts;
    private final GetOrdersByStatusUseCase getOrdersByStatus;

    @GetMapping("/sales")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SalesReportResponse>> salesReport(
            @RequestParam String from,
            @RequestParam String to) {
        var result = getSalesReport.execute(
                new SalesReportQuery(Instant.parse(from), Instant.parse(to)));
        return ResponseEntity.ok(ApiResponse.success(SalesReportResponse.from(result)));
    }

    @GetMapping("/top-products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<TopProductResponse>>> topProducts(
            @RequestParam(defaultValue = "10") int limit) {
        var results = getTopProducts.execute(limit);
        return ResponseEntity.ok(ApiResponse.success(
                results.stream().map(TopProductResponse::from).toList()));
    }

    @GetMapping("/orders-by-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<OrdersByStatusResponse>>> ordersByStatus() {
        var results = getOrdersByStatus.execute();
        return ResponseEntity.ok(ApiResponse.success(
                results.stream().map(OrdersByStatusResponse::from).toList()));
    }
}
