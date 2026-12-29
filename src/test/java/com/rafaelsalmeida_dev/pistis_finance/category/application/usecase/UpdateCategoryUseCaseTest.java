package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.input.CategoryInput;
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
class UpdateCategoryUseCaseTest {
    @Mock CategoryRepository repository;
    @Mock CategoryMapper mapper;
    @InjectMocks UpdateCategoryUseCase useCase;

    @Test
    void updatesActiveCategory() {
        UUID id = UUID.randomUUID();
        Category category = new Category(id, "Old", "Old description", LocalDateTime.now(), true);
        CategoryOutput output = new CategoryOutput(id, "New", "New description");
        when(repository.findByIdAndActivatedTrue(id)).thenReturn(Optional.of(category));
        when(repository.update(category)).thenReturn(category);
        when(mapper.toOutput(category)).thenReturn(output);

        CategoryOutput result = useCase.execute(id, new CategoryInput("New", "New description"));

        assertThat(category.getName()).isEqualTo("New");
        assertThat(category.getDescription()).isEqualTo("New description");
        verify(repository).update(category);
        assertThat(result).isEqualTo(output);
    }

    @Test
    void throwsForMissingOrInactiveCategoryWithoutUpdate() {
        UUID id = UUID.randomUUID();
        when(repository.findByIdAndActivatedTrue(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(id, new CategoryInput("New", "Description")))
                .isInstanceOf(CategoryNotFoundException.class);
        verify(repository, never()).update(any());
        verifyNoInteractions(mapper);
    }
}
