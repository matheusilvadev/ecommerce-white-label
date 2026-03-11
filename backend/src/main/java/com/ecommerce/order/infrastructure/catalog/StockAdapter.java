package com.ecommerce.order.infrastructure.catalog;

import com.ecommerce.catalog.application.command.UpdateProductStockCommand;
import com.ecommerce.catalog.application.usecase.UpdateProductStockUseCase;
import com.ecommerce.order.application.port.StockPort;
import com.ecommerce.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Implementa StockPort acessando o módulo catalog via UpdateProductStockUseCase.
 * Comunicação intra-processo — sem rede.
 */
@Component
@RequiredArgsConstructor
public class StockAdapter implements StockPort {

    private final UpdateProductStockUseCase updateProductStockUseCase;

    @Override
    public void reserveStock(UUID productId, int quantity) {
        try {
            updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, -quantity));
        } catch (IllegalArgumentException e) {
            throw new BusinessException("INSUFFICIENT_STOCK",
                "Estoque insuficiente para o produto: " + productId);
        }
    }

    @Override
    public void releaseStock(UUID productId, int quantity) {
        updateProductStockUseCase.execute(new UpdateProductStockCommand(productId, quantity));
    }
}
