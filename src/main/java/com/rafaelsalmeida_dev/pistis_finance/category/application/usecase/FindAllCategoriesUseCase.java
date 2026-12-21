package com.rafaelsalmeida_dev.pistis_finance.category.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.application.mapper.CategoryMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindAllCategoriesUseCase {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper mapper;

    public FindAllCategoriesUseCase(CategoryRepository categoryRepository, CategoryMapper mapper) {
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    public List<CategoryOutput> execute() {

        List<Category> categories = categoryRepository.findAll();

        return categories.stream().map(mapper::toOutput).toList();

    }
}
