package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.input.CategoryInput;
import com.rafaelsalmeida_dev.pistis_finance.category.application.mapper.CategoryMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PersistCategoryUseCaseTest {
    @Mock CategoryRepository repository;
    @Mock CategoryMapper mapper;
    @InjectMocks PersistCategoryUseCase useCase;

    @Test
    void persistsValidCategoryAndMapsSavedEntity() {
        CategoryInput input = new CategoryInput("Food", "Groceries");
        Category saved = new Category("Food", "Groceries");
        CategoryOutput output = new CategoryOutput(saved.getId(), "Food", "Groceries");
        when(repository.save(any(Category.class))).thenReturn(saved);
        when(mapper.toOutput(saved)).thenReturn(output);

        CategoryOutput result = useCase.execute(input);

        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Food");
        assertThat(captor.getValue().getDescription()).isEqualTo("Groceries");
        assertThat(captor.getValue().isActivated()).isTrue();
        verify(mapper).toOutput(saved);
        assertThat(result).isEqualTo(output);
    }
}
