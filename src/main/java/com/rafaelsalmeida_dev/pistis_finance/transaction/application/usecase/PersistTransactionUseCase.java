package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.input.TransactionInput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

@Service
public class PersistTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final TransactionMapper mapper;

    public PersistTransactionUseCase(TransactionRepository transactionRepository, CategoryRepository categoryRepository, TransactionMapper mapper) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.mapper = mapper;
    }

    public TransactionOutput execute(TransactionInput input) {

        var category = categoryRepository.findByIdAndActivatedTrue(input.categoryId())
                .orElseThrow(() -> new CategoryNotFoundException("Category not found!"));

        var transaction = transactionRepository.save(
                new Transaction(input.description(),
                        input.amount(),
                        input.type(),
                        input.date(),
                        input.notes(),
                        category.getId()));

        return mapper.toOutput(transaction);

    }
}
