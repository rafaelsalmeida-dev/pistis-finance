package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.controller;

import com.rafaelsalmeida_dev.pistis_finance.category.application.FindCategoryByIdUseCase;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto.CategoryResponse;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.mapper.CategoryRequestMapper;
import jakarta.websocket.server.PathParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final FindCategoryByIdUseCase findCategoryByIdUseCase;
    private final CategoryRequestMapper mapper;

    public CategoryController(FindCategoryByIdUseCase findCategoryByIdUseCase, CategoryRequestMapper mapper) {
        this.findCategoryByIdUseCase = findCategoryByIdUseCase;
        this.mapper = mapper;
    }

    @GetMapping("/{id}")
    public CategoryResponse findById(@PathVariable UUID id) {
        var category = findCategoryByIdUseCase.execute(id);

        return mapper.toResponse(category);

    }
}
