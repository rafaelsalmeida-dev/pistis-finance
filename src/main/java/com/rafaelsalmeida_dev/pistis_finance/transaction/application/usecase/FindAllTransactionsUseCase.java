package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.PageResult;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionFilter;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

@Service
public class FindAllTransactionsUseCase{

    private final TransactionRepository transactionRepository;
    private final TransactionMapper mapper;

    public FindAllTransactionsUseCase(TransactionRepository transactionRepository, TransactionMapper mapper) {
        this.transactionRepository = transactionRepository;
        this.mapper = mapper;
    }

    public PageResult<TransactionOutput> execute(TransactionFilter filter, int page, int size, String direction) {

        if(page < 0 || size < 1 || size > 100) {

            throw new IllegalArgumentException("Invalid pagination!");

        }



        return transactionRepository.findAll(filter, page,size,direction).map(mapper::toOutput);

    }


}
