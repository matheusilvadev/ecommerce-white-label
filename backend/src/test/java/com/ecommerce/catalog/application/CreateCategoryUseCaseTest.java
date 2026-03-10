package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.command.CreateCategoryCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.usecase.CreateCategoryUseCase;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.shared.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateCategoryUseCaseTest {

    @Mock CategoryRepository categoryRepository;
    @InjectMocks CreateCategoryUseCase createCategoryUseCase;

    @Test
    void shouldCreateCategorySuccessfully() {
        when(categoryRepository.existsBySlug(anyString())).thenReturn(false);
        when(categoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Category result = createCategoryUseCase.execute(new CreateCategoryCommand("Eletrônicos"));

        assertThat(result.getName()).isEqualTo("Eletrônicos");
        assertThat(result.getSlug()).isEqualTo("eletronicos");
        assertThat(result.isActive()).isTrue();
        assertThat(result.getId()).isNotNull();
    }

    @Test
    void shouldSaveCategoryToRepository() {
        when(categoryRepository.existsBySlug(anyString())).thenReturn(false);
        when(categoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        createCategoryUseCase.execute(new CreateCategoryCommand("Eletrônicos"));

        var captor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Eletrônicos");
    }

    @Test
    void shouldThrowWhenSlugAlreadyExists() {
        when(categoryRepository.existsBySlug("eletronicos")).thenReturn(true);

        assertThatThrownBy(() -> createCategoryUseCase.execute(new CreateCategoryCommand("Eletrônicos")))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("slug");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldThrowWithCorrectCodeWhenSlugExists() {
        when(categoryRepository.existsBySlug("eletronicos")).thenReturn(true);

        var ex = catchThrowableOfType(
            () -> createCategoryUseCase.execute(new CreateCategoryCommand("Eletrônicos")),
            BusinessException.class);

        assertThat(ex.getCode()).isEqualTo("SLUG_ALREADY_EXISTS");
    }

    @Test
    void shouldCheckSlugBeforeSaving() {
        when(categoryRepository.existsBySlug("eletronicos")).thenReturn(false);
        when(categoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        createCategoryUseCase.execute(new CreateCategoryCommand("Eletrônicos"));

        var inOrder = inOrder(categoryRepository);
        inOrder.verify(categoryRepository).existsBySlug("eletronicos");
        inOrder.verify(categoryRepository).save(any());
    }
}
