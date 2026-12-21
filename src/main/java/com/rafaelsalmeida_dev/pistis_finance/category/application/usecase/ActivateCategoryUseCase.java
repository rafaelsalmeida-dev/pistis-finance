package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ActivateCategoryUseCase {

    private final CategoryRepository categoryRepository;

    public ActivateCategoryUseCase(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public void execute(UUID id) {

        var category = categoryRepository.findById(id).
                orElseThrow(() -> new CategoryNotFoundException("Category not found!"));

        category.activate();

        categoryRepository.save(category);

    }
}
