package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.mapper.CategoryMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FindCategoryByIdUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper mapper;

    public FindCategoryByIdUseCase(CategoryRepository categoryRepository, CategoryMapper mapper) {
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    public CategoryOutput execute(UUID id) {

        var category = categoryRepository.findById(id).orElseThrow
                (() -> new CategoryNotFoundException("Category not found!"));

        return mapper.toOutput(category);

    }
}
