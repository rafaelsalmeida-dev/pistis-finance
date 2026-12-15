package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.controller;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.PersistTransactionUseCase;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.PersistTransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.CreateTransactionRequest;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.CreateTransactionResponse;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.mapper.TransactionRequestMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

   private final PersistTransactionUseCase persistTransactionUseCase;
   private final TransactionRequestMapper mapper;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase, TransactionRequestMapper mapper) {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public CreateTransactionResponse save(@RequestBody @Valid CreateTransactionRequest request) {
        PersistTransactionOutput transaction = persistTransactionUseCase.execute(mapper.toInput(request));

        return mapper.toDto(transaction);
    }
}
