package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.mapper;

import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.entity.CategoryEntity;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.entity.TransactionEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(componentModel = "spring")
public interface TransactionEntityMapper {

    @Mapping(target = "category", source = "categoryId")
    TransactionEntity toEntity(Transaction transaction);

    default CategoryEntity map(UUID categoryId) {
        if (categoryId == null) {
            return null;
        }

        CategoryEntity category = new CategoryEntity();
        category.setId(categoryId);

        return category;
    }

    default Transaction toDomain(TransactionEntity entity) {
        if (entity == null) {
            return null;
        }

        return new Transaction(
                entity.getId(),
                entity.getDescription(),
                entity.getAmount(),
                entity.getType(),
                entity.getDate(),
                entity.getNotes(),
                entity.getCategory().getId()
        );
    }

}
