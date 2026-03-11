package com.ecommerce.report.application.usecase;

import com.ecommerce.report.application.dto.TopProductResult;
import com.ecommerce.report.application.port.TopProductsRepository;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetTopProductsUseCase {

    private final TopProductsRepository repository;

    public List<TopProductResult> execute(int limit) {
        if (limit <= 0 || limit > 100) {
            throw new BusinessException("INVALID_LIMIT", "O limite deve estar entre 1 e 100");
        }
        return repository.getTopProducts(limit);
    }
}
