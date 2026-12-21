package com.rafaelsalmeida_dev.pistis_finance.category.domain.repository;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {

    List<Category> findAll();
    Optional<Category> findById(UUID id);
    Category save(Category category);
    Category update(Category category);
    Optional<Category> findByIdAndActivatedTrue(UUID id);

}
