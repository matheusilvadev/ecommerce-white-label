package com.ecommerce.report.application;

import com.ecommerce.report.application.dto.OrdersByStatusResult;
import com.ecommerce.report.application.port.OrdersByStatusRepository;
import com.ecommerce.report.application.usecase.GetOrdersByStatusUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetOrdersByStatusUseCaseTest {

    @Mock OrdersByStatusRepository repository;
    @InjectMocks GetOrdersByStatusUseCase useCase;

    @Test
    void shouldReturnAllStatusCountsFromRepository() {
        List<OrdersByStatusResult> expected = List.of(
                new OrdersByStatusResult("PENDING", 3L),
                new OrdersByStatusResult("PAID", 7L));
        when(repository.getOrdersByStatus()).thenReturn(expected);

        List<OrdersByStatusResult> result = useCase.execute();

        assertThat(result).isEqualTo(expected);
        verify(repository).getOrdersByStatus();
    }

    @Test
    void shouldReturnEmptyListWhenRepositoryReturnsEmpty() {
        when(repository.getOrdersByStatus()).thenReturn(List.of());

        List<OrdersByStatusResult> result = useCase.execute();

        assertThat(result).isEmpty();
    }
}
