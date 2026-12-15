package com.rafaelsalmeida_dev.pistis_finance.category.domain.repository;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepository {

    Optional<Category> findById(UUID id);

}
