package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteCategoryUseCaseTest {
    @Mock CategoryRepository repository;
    @InjectMocks DeleteCategoryUseCase useCase;

    @Test
    void logicallyDeactivatesExistingCategory() {
        UUID id = UUID.randomUUID();
        Category category = new Category(id, "Food", "Groceries", LocalDateTime.now(), true);
        when(repository.findById(id)).thenReturn(Optional.of(category));

        useCase.execute(id);

        assertThat(category.isActivated()).isFalse();
        verify(repository).save(category);
    }

    @Test
    void throwsAndDoesNotSaveWhenCategoryIsMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(id)).isInstanceOf(CategoryNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void rejectsAlreadyDeactivatedCategory() {
        UUID id = UUID.randomUUID();
        Category category = new Category(id, "Food", "Groceries", LocalDateTime.now(), false);
        when(repository.findById(id)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> useCase.execute(id)).isInstanceOf(RuntimeException.class);
        verify(repository, never()).save(any());
    }
}
