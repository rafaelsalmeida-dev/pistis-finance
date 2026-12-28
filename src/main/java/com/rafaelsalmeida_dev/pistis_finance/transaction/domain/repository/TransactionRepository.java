package com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {

    Transaction save(Transaction transaction);
    PageResult<Transaction> findAll(int page, int size, String direction);
    PageResult<Transaction> findAllByType(TransactionType type, int page, int size, String direction);
    Optional<Transaction> findById(UUID id);
    void delete(Transaction transaction);
    Transaction update(Transaction transaction);

}
