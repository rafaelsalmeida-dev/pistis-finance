package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.input.CategoryInput;
import com.rafaelsalmeida_dev.pistis_finance.category.application.mapper.CategoryMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdateCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    public UpdateCategoryUseCase(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    public CategoryOutput execute(UUID id, CategoryInput input) {

        var category = categoryRepository.findByIdAndActivatedTrue(id)
                .orElseThrow(() -> new CategoryNotFoundException("Category not found!"));

        category.update(input.name(), input.description());

        var updatedCategory = categoryRepository.update(category);

        return categoryMapper.toOutput(updatedCategory);

    }
}
