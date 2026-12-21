package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.repository;

import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CategoryEntityRepository extends JpaRepository<CategoryEntity, UUID> {

    List<CategoryEntity> findAllByActivatedTrue();
    Optional<CategoryEntity> findByIdAndActivatedTrue(UUID id);
    
}
