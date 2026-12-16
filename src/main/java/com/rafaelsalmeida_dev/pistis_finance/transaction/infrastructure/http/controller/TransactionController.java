package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.controller;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase.FindAllTransactionsUseCase;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase.PersistTransactionUseCase;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.CreateTransactionRequest;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.TransactionResponse;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.mapper.TransactionHttpMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

   private final PersistTransactionUseCase persistTransactionUseCase;
   private final FindAllTransactionsUseCase findAllTransactionsUseCase;
   private final TransactionHttpMapper mapper;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase, FindAllTransactionsUseCase findAllTransactionsUseCase, TransactionHttpMapper mapper) {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.findAllTransactionsUseCase = findAllTransactionsUseCase;
        this.mapper = mapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<TransactionResponse> findAll(@RequestParam(value = "page", defaultValue = "0") Integer page,
                                             @RequestParam(value = "size", defaultValue = "12") Integer size,
                                             @RequestParam(value = "direction", defaultValue = "desc") String direction) {

        return mapper.toPage(findAllTransactionsUseCase.execute(page,size,direction));

    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> save(@RequestBody @Valid CreateTransactionRequest request) {
        TransactionOutput transaction = persistTransactionUseCase.execute(mapper.toInput(request));

        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(transaction));
    }
}
