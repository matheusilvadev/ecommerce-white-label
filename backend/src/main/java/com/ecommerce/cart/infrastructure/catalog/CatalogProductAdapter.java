package com.ecommerce.cart.infrastructure.catalog;

import com.ecommerce.cart.application.dto.ProductInfo;
import com.ecommerce.cart.application.port.ProductCatalogPort;
import com.ecommerce.catalog.application.usecase.GetProductUseCase;
import com.ecommerce.catalog.domain.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Adaptador que implementa ProductCatalogPort acessando o módulo catalog
 * via GetProductUseCase (interface publicada do módulo).
 * Comunicação intra-processo — sem rede.
 */
@Component
@RequiredArgsConstructor
public class CatalogProductAdapter implements ProductCatalogPort {

    private final GetProductUseCase getProductUseCase;

    @Override
    public ProductInfo findById(UUID productId) {
        Product product = getProductUseCase.execute(productId, false);
        return new ProductInfo(product.getId(), product.getName(), product.getPrice().getAmount());
    }
}
