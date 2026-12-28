package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.service;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.PageResult;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.entity.TransactionEntity;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.mapper.TransactionEntityMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.repository.TransactionEntityRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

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

    @Override
    public PageResult<Transaction> findAll(int page, int size, String direction) {

        Pageable pageable = getPageable(page, size, direction);

        var transactions = transactionEntityRepository.findAll(pageable).map(mapper::toDomain);

        return new PageResult<>(
                transactions.getContent(),
                transactions.getNumber(),
                transactions.getSize(),
                transactions.getTotalElements(),
                direction
        );
    }

    @Override
    public PageResult<Transaction> findAllByType(TransactionType type, int page, int size, String direction) {

        Pageable pageable = getPageable(page, size, direction);

        var transactions = transactionEntityRepository.findAllByType(type, pageable).map(mapper::toDomain);

        return new PageResult<>(
                transactions.getContent(),
                transactions.getNumber(),
                transactions.getSize(),
                transactions.getTotalElements(),
                direction
        );

    }

    @Override
    public Optional<Transaction> findById(UUID id) {
        return transactionEntityRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Transaction update(Transaction transaction) {

        var entity = mapper.toEntity(transaction);

        var savedTransactionEntity = transactionEntityRepository.save(entity);

        return mapper.toDomain(savedTransactionEntity);

    }

    @Override
    public void delete(Transaction transaction) {
        var entity = mapper.toEntity(transaction);
        transactionEntityRepository.delete(entity);
    }

    private static @NonNull Pageable getPageable(int page, int size, String direction) {
        var sortDirection = "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, "date"));
        return pageable;
    }
}
