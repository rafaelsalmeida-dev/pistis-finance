package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.input.TransactionInput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.exception.TransactionNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UpdateTransactionUseCase {

    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final CategoryRepository categoryRepository;

    public UpdateTransactionUseCase(TransactionRepository transactionRepository, TransactionMapper transactionMapper, CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.transactionMapper = transactionMapper;
        this.categoryRepository = categoryRepository;
    }

    public TransactionOutput execute(UUID id, TransactionInput input) {

        var transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found!"));

        categoryRepository.findByIdAndActivatedTrue(input.categoryId())
                .orElseThrow(() -> new CategoryNotFoundException("Category not found!"));


        transaction.update(input.description(),
                input.amount(),
                input.type(),
                input.date(),
                input.notes(),
                input.categoryId());

        var updatedTransaction = transactionRepository.update(transaction);

        return transactionMapper.toOutput(updatedTransaction);

    }
}
