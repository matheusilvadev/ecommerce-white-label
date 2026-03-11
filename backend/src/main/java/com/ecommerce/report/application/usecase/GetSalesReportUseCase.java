package com.ecommerce.report.application.usecase;

import com.ecommerce.report.application.dto.SalesReportResult;
import com.ecommerce.report.application.port.SalesReportRepository;
import com.ecommerce.report.application.query.SalesReportQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetSalesReportUseCase {

    private final SalesReportRepository repository;

    public SalesReportResult execute(SalesReportQuery query) {
        return repository.getSalesReport(query.from(), query.to());
    }
}
