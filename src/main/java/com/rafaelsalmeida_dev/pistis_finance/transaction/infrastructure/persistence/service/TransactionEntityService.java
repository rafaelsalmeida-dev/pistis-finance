package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.service;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.entity.TransactionEntity;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.mapper.TransactionEntityMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.repository.TransactionEntityRepository;
import org.springframework.stereotype.Service;

@Service
public class TransactionEntityService implements TransactionRepository {

    private final TransactionEntityRepository transactionEntityRepository;
    private final TransactionEntityMapper mapper;

    public TransactionEntityService(TransactionEntityRepository transactionEntityRepository, TransactionEntityMapper mapper) {
        this.transactionEntityRepository = transactionEntityRepository;
        this.mapper = mapper;
    }

    @Override
    public Transaction save(Transaction transaction) {
        TransactionEntity entity = mapper.toEntity(transaction);

        TransactionEntity savedTransaction = transactionEntityRepository.save(entity);

        return mapper.toDomain(savedTransaction);

    }
}
