package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.controller;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase.DeleteTransactionUseCase;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase.FindAllTransactionsUseCase;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase.FindTransactionByIdUseCase;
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
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

   private final PersistTransactionUseCase persistTransactionUseCase;
   private final FindAllTransactionsUseCase findAllTransactionsUseCase;
   private final FindTransactionByIdUseCase findTransactionByIdUseCase;
   private final DeleteTransactionUseCase deleteTransactionUseCase;
   private final TransactionHttpMapper mapper;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase, FindAllTransactionsUseCase findAllTransactionsUseCase, FindTransactionByIdUseCase findTransactionByIdUseCase, DeleteTransactionUseCase deleteTransactionUseCase, TransactionHttpMapper mapper) {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.findAllTransactionsUseCase = findAllTransactionsUseCase;
        this.findTransactionByIdUseCase = findTransactionByIdUseCase;
        this.deleteTransactionUseCase = deleteTransactionUseCase;
        this.mapper = mapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<TransactionResponse> findAll(@RequestParam(value = "page", defaultValue = "0") Integer page,
                                             @RequestParam(value = "size", defaultValue = "12") Integer size,
                                             @RequestParam(value = "direction", defaultValue = "desc") String direction) {

        return mapper.toPage(findAllTransactionsUseCase.execute(page,size,direction));

    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public TransactionResponse findById(@PathVariable UUID id) {

        var transaction = findTransactionByIdUseCase.execute(id);

        return mapper.toDto(transaction);

    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> save(@RequestBody @Valid CreateTransactionRequest request) {
        TransactionOutput transaction = persistTransactionUseCase.execute(mapper.toInput(request));

        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(transaction));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        deleteTransactionUseCase.execute(id);
    }
}
