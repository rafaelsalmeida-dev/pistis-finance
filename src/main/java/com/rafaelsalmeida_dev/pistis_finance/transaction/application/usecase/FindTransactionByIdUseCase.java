package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.exception.TransactionNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class FindTransactionByIdUseCase {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper mapper;

    public FindTransactionByIdUseCase(TransactionRepository transactionRepository, TransactionMapper mapper) {
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
    }

    public TransactionOutput execute(UUID id) {

        var transaction = transactionRepository.findById(id).orElseThrow(() -> new TransactionNotFoundException("Transaction not found!"));

        return mapper.toOutput(transaction);

    }
}
