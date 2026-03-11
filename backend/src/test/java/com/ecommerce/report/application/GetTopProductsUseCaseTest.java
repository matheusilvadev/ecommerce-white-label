package com.ecommerce.report.application;

import com.ecommerce.report.application.dto.TopProductResult;
import com.ecommerce.report.application.port.TopProductsRepository;
import com.ecommerce.report.application.usecase.GetTopProductsUseCase;
import com.ecommerce.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetTopProductsUseCaseTest {

    @Mock TopProductsRepository repository;
    @InjectMocks GetTopProductsUseCase useCase;

    @Test
    void shouldReturnTopProductsFromRepository() {
        List<TopProductResult> expected = List.of(
                new TopProductResult(UUID.randomUUID(), "Produto A", 10L, new BigDecimal("299.90")));
        when(repository.getTopProducts(5)).thenReturn(expected);

        List<TopProductResult> result = useCase.execute(5);

        assertThat(result).isEqualTo(expected);
        verify(repository).getTopProducts(5);
    }

    @Test
    void shouldThrowBusinessExceptionForZeroLimit() {
        assertThatThrownBy(() -> useCase.execute(0))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void shouldThrowBusinessExceptionWhenLimitExceedsMax() {
        assertThatThrownBy(() -> useCase.execute(101))
                .isInstanceOf(BusinessException.class);
    }
}
