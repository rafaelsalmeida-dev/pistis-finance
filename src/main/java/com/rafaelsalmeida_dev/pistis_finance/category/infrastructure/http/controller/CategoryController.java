package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.controller;

import com.rafaelsalmeida_dev.pistis_finance.category.application.usecase.*;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto.CategoryRequest;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto.CategoryResponse;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.mapper.CategoryRequestMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final FindAllCategoriesUseCase findAllCategoriesUseCase;
    private final FindCategoryByIdUseCase findCategoryByIdUseCase;
    private final PersistCategoryUseCase persistCategoryUseCase;
    private final UpdateCategoryUseCase updateCategoryUseCase;
    private final DeleteCategoryUseCase deleteCategoryUseCase;
    private final ActivateCategoryUseCase activateCategoryUseCase;
    private final CategoryRequestMapper mapper;

    public CategoryController(FindAllCategoriesUseCase findAllCategoriesUseCase, FindCategoryByIdUseCase findCategoryByIdUseCase, PersistCategoryUseCase persistCategoryUseCase, UpdateCategoryUseCase updateCategoryUseCase, DeleteCategoryUseCase deleteCategoryUseCase, ActivateCategoryUseCase activateCategoryUseCase, CategoryRequestMapper mapper) {
        this.findAllCategoriesUseCase = findAllCategoriesUseCase;
        this.findCategoryByIdUseCase = findCategoryByIdUseCase;
        this.persistCategoryUseCase = persistCategoryUseCase;
        this.updateCategoryUseCase = updateCategoryUseCase;
        this.deleteCategoryUseCase = deleteCategoryUseCase;
        this.activateCategoryUseCase = activateCategoryUseCase;
        this.mapper = mapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<CategoryResponse> findAll() {
        var categories = findAllCategoriesUseCase.execute();

        return categories.stream().map(mapper::toResponse).toList();

    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public CategoryResponse findById(@PathVariable UUID id) {
        var category = findCategoryByIdUseCase.execute(id);

        return mapper.toResponse(category);

    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CategoryResponse> save(@RequestBody @Valid CategoryRequest request) {

        var category = persistCategoryUseCase.execute(mapper.toInput(request));

        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(category));

    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public CategoryResponse update(@PathVariable UUID id, @RequestBody @Valid CategoryRequest request) {

        var category = updateCategoryUseCase.execute(id, mapper.toInput(request));

        return mapper.toResponse(category);

    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        deleteCategoryUseCase.execute(id);
    }

    @PatchMapping("/{id}/activate")
    public void activateCategory(@PathVariable UUID id) {
        activateCategoryUseCase.execute(id);
    }
}
