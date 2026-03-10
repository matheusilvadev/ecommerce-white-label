package com.ecommerce.catalog.interface_;

import com.ecommerce.catalog.application.command.CreateCategoryCommand;
import com.ecommerce.catalog.application.command.UpdateCategoryCommand;
import com.ecommerce.catalog.application.usecase.*;
import com.ecommerce.catalog.interface_.dto.request.CreateCategoryRequest;
import com.ecommerce.catalog.interface_.dto.request.UpdateCategoryRequest;
import com.ecommerce.catalog.interface_.dto.response.CategoryResponse;
import com.ecommerce.shared.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CreateCategoryUseCase createCategoryUseCase;
    private final UpdateCategoryUseCase updateCategoryUseCase;
    private final DeleteCategoryUseCase deleteCategoryUseCase;
    private final ListCategoriesUseCase listCategoriesUseCase;

    @GetMapping
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> list() {
        var categories = listCategoriesUseCase.execute(false).stream()
            .map(CategoryResponse::from).toList();
        return ResponseEntity.ok(ApiResponse.success(categories));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
        @Valid @RequestBody CreateCategoryRequest request
    ) {
        var category = createCategoryUseCase.execute(new CreateCategoryCommand(request.name()));
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success(CategoryResponse.from(category)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
        @PathVariable UUID id,
        @Valid @RequestBody UpdateCategoryRequest request
    ) {
        var category = updateCategoryUseCase.execute(new UpdateCategoryCommand(id, request.name()));
        return ResponseEntity.ok(ApiResponse.success(CategoryResponse.from(category)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteCategoryUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
