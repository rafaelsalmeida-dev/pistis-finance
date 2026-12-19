package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.input.CategoryInput;
import com.rafaelsalmeida_dev.pistis_finance.category.application.mapper.CategoryMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;

@Service
public class PersistCategoryUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper mapper;

    public PersistCategoryUseCase(CategoryRepository categoryRepository, CategoryMapper mapper) {
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    public CategoryOutput execute(CategoryInput input) {

        var category = new Category(input.name(), input.description());

        var savedCategory = categoryRepository.save(category);

        return mapper.toOutput(savedCategory);


    }
}
