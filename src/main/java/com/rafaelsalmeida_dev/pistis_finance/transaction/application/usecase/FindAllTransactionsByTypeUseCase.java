package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.PageResult;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class FindAllTransactionsByTypeUseCase {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper mapper;

    public FindAllTransactionsByTypeUseCase(TransactionRepository transactionRepository, TransactionMapper mapper) {
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
    }

    public PageResult<TransactionOutput> execute(String type, int page, int size, String direction) {

        if(page < 0 || size < 1 || size > 100) {

            throw new IllegalArgumentException("Invalid pagination!");

        }

        TransactionType transactionType;

        try {
            transactionType = TransactionType.valueOf(
                    type.toUpperCase()
            );
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid transaction type. Allowed values: INCOME, EXPENSE."
            );
        }

        return transactionRepository.findAllByType(transactionType, page, size, direction).map(mapper::toOutput);


    }
}
