package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.mapper.CategoryMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindAllCategoriesUseCaseTest {
    @Mock CategoryRepository repository;
    @Mock CategoryMapper mapper;
    @InjectMocks FindAllCategoriesUseCase useCase;

    @Test
    void mapsAllExistingCategories() {
        Category first = new Category("Food", "Groceries");
        Category second = new Category("Home", "Rent");
        CategoryOutput firstOutput = new CategoryOutput(first.getId(), "Food", "Groceries");
        CategoryOutput secondOutput = new CategoryOutput(second.getId(), "Home", "Rent");
        when(repository.findAll()).thenReturn(List.of(first, second));
        when(mapper.toOutput(first)).thenReturn(firstOutput);
        when(mapper.toOutput(second)).thenReturn(secondOutput);

        assertThat(useCase.execute()).containsExactly(firstOutput, secondOutput);
        verify(mapper).toOutput(first);
        verify(mapper).toOutput(second);
    }

    @Test
    void returnsEmptyListWhenRepositoryHasNoCategories() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(useCase.execute()).isEmpty();
    }
}
