package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.mapper;

import com.rafaelsalmeida_dev.pistis_finance.category.application.input.CategoryInput;
import com.rafaelsalmeida_dev.pistis_finance.category.application.output.CategoryOutput;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto.CategoryRequest;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto.CategoryResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CategoryRequestMapper {

    CategoryResponse toResponse(CategoryOutput output);
    CategoryInput toInput(CategoryRequest request);

}
