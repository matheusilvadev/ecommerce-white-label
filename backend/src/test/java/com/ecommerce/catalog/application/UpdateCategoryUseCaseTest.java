package com.ecommerce.catalog.application;

import com.ecommerce.catalog.application.command.UpdateCategoryCommand;
import com.ecommerce.catalog.application.port.CategoryRepository;
import com.ecommerce.catalog.application.usecase.UpdateCategoryUseCase;
import com.ecommerce.catalog.domain.Category;
import com.ecommerce.shared.exception.BusinessException;
import com.ecommerce.shared.exception.NotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UpdateCategoryUseCaseTest {

    @Mock CategoryRepository categoryRepository;
    @InjectMocks UpdateCategoryUseCase updateCategoryUseCase;

    @Test
    void shouldUpdateCategoryNameAndSlug() {
        UUID id = UUID.randomUUID();
        Category category = Category.create("Eletrônicos");
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsBySlug("computadores")).thenReturn(false);
        when(categoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Category result = updateCategoryUseCase.execute(new UpdateCategoryCommand(id, "Computadores"));

        assertThat(result.getName()).isEqualTo("Computadores");
        assertThat(result.getSlug()).isEqualTo("computadores");
    }

    @Test
    void shouldPersistUpdatedCategory() {
        UUID id = UUID.randomUUID();
        Category category = Category.create("Eletrônicos");
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsBySlug(anyString())).thenReturn(false);
        when(categoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        updateCategoryUseCase.execute(new UpdateCategoryCommand(id, "Computadores"));

        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void shouldThrowWhenCategoryDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> updateCategoryUseCase.execute(new UpdateCategoryCommand(id, "Computadores")))
            .isInstanceOf(NotFoundException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenNewSlugAlreadyExistsForDifferentCategory() {
        UUID id = UUID.randomUUID();
        Category category = Category.create("Eletrônicos");
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.existsBySlug("computadores")).thenReturn(true);

        assertThatThrownBy(() -> updateCategoryUseCase.execute(new UpdateCategoryCommand(id, "Computadores")))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("slug");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    void shouldAllowRenameToSameName() {
        // Renomear para o mesmo nome (mesmo slug) não deve lançar exceção
        UUID id = UUID.randomUUID();
        Category category = Category.create("Eletrônicos"); // slug = "eletronicos"
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        // use case não deve chamar existsBySlug quando o slug não muda
        assertThatCode(() -> updateCategoryUseCase.execute(new UpdateCategoryCommand(id, "Eletrônicos")))
            .doesNotThrowAnyException();
    }
}
