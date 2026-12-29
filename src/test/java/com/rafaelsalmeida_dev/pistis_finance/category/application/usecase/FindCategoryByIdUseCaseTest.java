package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.mapper.CategoryMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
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
class FindCategoryByIdUseCaseTest {
    @Mock CategoryRepository repository;
    @Mock CategoryMapper mapper;
    @InjectMocks FindCategoryByIdUseCase useCase;

    @Test
    void findsExistingCategory() {
        UUID id = UUID.randomUUID();
        Category category = new Category(id, "Food", "Groceries", LocalDateTime.now(), true);
        CategoryOutput output = new CategoryOutput(id, "Food", "Groceries");
        when(repository.findById(id)).thenReturn(Optional.of(category));
        when(mapper.toOutput(category)).thenReturn(output);

        assertThat(useCase.execute(id)).isEqualTo(output);
        verify(repository).findById(id);
        verify(mapper).toOutput(category);
    }

    @Test
    void throwsWhenCategoryDoesNotExistAndDoesNotMap() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(id)).isInstanceOf(CategoryNotFoundException.class);
        verify(repository).findById(id);
        verifyNoMoreInteractions(mapper);
    }
}
