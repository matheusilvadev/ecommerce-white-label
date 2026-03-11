package com.ecommerce.report.application;

import com.ecommerce.report.application.dto.SalesReportResult;
import com.ecommerce.report.application.port.SalesReportRepository;
import com.ecommerce.report.application.query.SalesReportQuery;
import com.ecommerce.report.application.usecase.GetSalesReportUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetSalesReportUseCaseTest {

    @Mock SalesReportRepository repository;
    @InjectMocks GetSalesReportUseCase useCase;

    private static final Instant FROM = Instant.parse("2024-01-01T00:00:00Z");
    private static final Instant TO   = Instant.parse("2024-12-31T23:59:59Z");

    @Test
    void shouldDelegateToRepositoryWithCorrectPeriod() {
        when(repository.getSalesReport(FROM, TO))
                .thenReturn(new SalesReportResult(BigDecimal.ZERO, 0L, BigDecimal.ZERO));

        useCase.execute(new SalesReportQuery(FROM, TO));

        verify(repository).getSalesReport(FROM, TO);
    }

    @Test
    void shouldReturnResultFromRepository() {
        SalesReportResult expected = new SalesReportResult(
                new BigDecimal("1500.00"), 5L, new BigDecimal("300.00"));
        when(repository.getSalesReport(FROM, TO)).thenReturn(expected);

        SalesReportResult result = useCase.execute(new SalesReportQuery(FROM, TO));

        assertThat(result).isEqualTo(expected);
    }
}
