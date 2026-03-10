package com.ecommerce.catalog.interface_;

import com.ecommerce.catalog.application.command.*;
import com.ecommerce.catalog.application.query.ProductFilter;
import com.ecommerce.catalog.application.usecase.*;
import com.ecommerce.catalog.domain.Money;
import com.ecommerce.catalog.interface_.dto.request.CreateProductRequest;
import com.ecommerce.catalog.interface_.dto.request.UpdateProductRequest;
import com.ecommerce.catalog.interface_.dto.request.UpdateStockRequest;
import com.ecommerce.catalog.interface_.dto.response.ProductResponse;
import com.ecommerce.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final CreateProductUseCase      createProductUseCase;
    private final UpdateProductUseCase      updateProductUseCase;
    private final DeleteProductUseCase      deleteProductUseCase;
    private final GetProductUseCase         getProductUseCase;
    private final ListProductsUseCase       listProductsUseCase;
    private final UpdateProductStockUseCase updateStockUseCase;
    private final ActivateProductUseCase    activateProductUseCase;
    private final DeactivateProductUseCase  deactivateProductUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> list(
        @RequestParam(required = false) UUID       categoryId,
        @RequestParam(required = false) String     search,
        @RequestParam(required = false) BigDecimal minPrice,
        @RequestParam(required = false) BigDecimal maxPrice,
        Authentication authentication
    ) {
        boolean isAdmin  = isAdmin(authentication);
        var filter   = new ProductFilter(categoryId, search, minPrice, maxPrice);
        var products = listProductsUseCase.execute(filter, isAdmin).stream()
            .map(ProductResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getById(
        @PathVariable UUID id,
        Authentication authentication
    ) {
        boolean isAdmin = isAdmin(authentication);
        var product = getProductUseCase.execute(id, isAdmin);
        return ResponseEntity.ok(ApiResponse.success(ProductResponse.from(product)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> create(
        @Valid @RequestBody CreateProductRequest request
    ) {
        var money   = Money.of(request.price().amount(), request.price().currency());
        var command = new CreateProductCommand(request.name(), request.description(),
            money, request.categoryId());
        var product = createProductUseCase.execute(command);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(ProductResponse.from(product)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateProductRequest request
    ) {
        var money   = Money.of(request.price().amount(), request.price().currency());
        var command = new UpdateProductCommand(id, request.name(), request.description(),
            money, request.categoryId());
        var product = updateProductUseCase.execute(command);
        return ResponseEntity.ok(ApiResponse.success(ProductResponse.from(product)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteProductUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> activate(@PathVariable UUID id) {
        var product = activateProductUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.success(ProductResponse.from(product)));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> deactivate(@PathVariable UUID id) {
        var product = deactivateProductUseCase.execute(id);
        return ResponseEntity.ok(ApiResponse.success(ProductResponse.from(product)));
    }

    @PutMapping("/{id}/stock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ProductResponse>> updateStock(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateStockRequest request
    ) {
        var product = updateStockUseCase.execute(new UpdateProductStockCommand(id, request.delta()));
        return ResponseEntity.ok(ApiResponse.success(ProductResponse.from(product)));
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    private boolean isAdmin(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) return false;
        return auth.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
