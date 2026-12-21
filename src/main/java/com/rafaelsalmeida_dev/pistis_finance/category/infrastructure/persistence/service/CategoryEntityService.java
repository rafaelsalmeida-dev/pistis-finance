package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.service;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.entity.CategoryEntity;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.mapper.CategoryEntityMapper;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.repository.CategoryEntityRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CategoryEntityService implements CategoryRepository {

    private final CategoryEntityRepository repository;
    private final CategoryEntityMapper mapper;

    public CategoryEntityService(CategoryEntityRepository repository, CategoryEntityMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<Category> findAll() {
        List<CategoryEntity> categoryEntities = repository.findAllByActivatedTrue();

        return categoryEntities.stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<Category> findById(UUID id) {
        return repository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Category save(Category category) {
        var entity = mapper.toEntity(category);

        var savedCategory = repository.save(entity);

        return mapper.toDomain(savedCategory);

    }

    @Override
    public Category update(Category category) {
        var entity = mapper.toEntity(category);

        var updatedCategory = repository.save(entity);

        return mapper.toDomain(updatedCategory);

    }

    @Override
    public Optional<Category> findByIdAndActivatedTrue(UUID id) {
        return repository.findByIdAndActivatedTrue(id)
                .map(mapper::toDomain);
    }
}
