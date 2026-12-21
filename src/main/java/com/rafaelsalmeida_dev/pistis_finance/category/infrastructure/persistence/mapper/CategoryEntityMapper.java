package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.mapper;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.entity.CategoryEntity;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CategoryEntityMapper {
    CategoryEntity toEntity(Category category);

    default Category toDomain(CategoryEntity entity) {
        if(entity == null) {
            return null;
        }

        return new Category(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getCreatedAt(),
                entity.isActivated()
        );
    }

}
