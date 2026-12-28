package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.repository;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public interface TransactionEntityRepository extends JpaRepository<TransactionEntity, UUID> {

    @Query("""
        select t from TransactionEntity t
        where (:type is null or t.type = :type)
         and (:categoryId is null or t.category.id = :categoryId)
         and t.date >= :start
         and t.date <= :end
        """)
    Page<TransactionEntity> findByFilter(TransactionType type, UUID categoryId, LocalDate start, LocalDate end, Pageable pageable);

}
