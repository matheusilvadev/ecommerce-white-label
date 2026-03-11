package com.ecommerce.report.application.usecase;

import com.ecommerce.report.application.dto.OrdersByStatusResult;
import com.ecommerce.report.application.port.OrdersByStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetOrdersByStatusUseCase {

    private final OrdersByStatusRepository repository;

    public List<OrdersByStatusResult> execute() {
        return repository.getOrdersByStatus();
    }
}
