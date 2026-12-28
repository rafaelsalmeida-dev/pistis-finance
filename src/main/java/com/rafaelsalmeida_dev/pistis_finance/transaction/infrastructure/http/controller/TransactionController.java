package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.controller;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase.*;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.TransactionRequest;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.TransactionResponse;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.mapper.TransactionHttpMapper;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

   private final PersistTransactionUseCase persistTransactionUseCase;
   private final FindAllTransactionsUseCase findAllTransactionsUseCase;
   private final FindAllTransactionsByTypeUseCase findAllTransactionsByTypeUseCase;
   private final FindTransactionByIdUseCase findTransactionByIdUseCase;
   private final UpdateTransactionUseCase updateTransactionUseCase;
   private final DeleteTransactionUseCase deleteTransactionUseCase;
   private final TransactionHttpMapper mapper;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase, FindAllTransactionsUseCase findAllTransactionsUseCase, FindAllTransactionsByTypeUseCase findAllTransactionsByTypeUseCase, FindTransactionByIdUseCase findTransactionByIdUseCase, UpdateTransactionUseCase updateTransactionUseCase, DeleteTransactionUseCase deleteTransactionUseCase, TransactionHttpMapper mapper) {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.findAllTransactionsUseCase = findAllTransactionsUseCase;
        this.findAllTransactionsByTypeUseCase = findAllTransactionsByTypeUseCase;
        this.findTransactionByIdUseCase = findTransactionByIdUseCase;
        this.updateTransactionUseCase = updateTransactionUseCase;
        this.deleteTransactionUseCase = deleteTransactionUseCase;
        this.mapper = mapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<TransactionResponse> findAll(@RequestParam(value = "page", defaultValue = "0") Integer page,
                                             @RequestParam(value = "size", defaultValue = "12") Integer size,
                                             @RequestParam(value = "direction", defaultValue = "desc") String direction) {

        return mapper.toPage(findAllTransactionsUseCase.execute(page,size,direction));

    }

    @GetMapping(value = "/type", produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<TransactionResponse> findAllByType(
            @RequestParam(value = "type") String type,
            @RequestParam(value = "page", defaultValue = "0") Integer page,
            @RequestParam(value = "size", defaultValue = "12") Integer size,
            @RequestParam(value = "direction", defaultValue = "desc") String direction) {

        return mapper.toPage(findAllTransactionsByTypeUseCase.execute(type,page,size,direction));

    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public TransactionResponse findById(@PathVariable UUID id) {

        var transaction = findTransactionByIdUseCase.execute(id);

        return mapper.toDto(transaction);

    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<TransactionResponse> save(@RequestBody @Valid TransactionRequest request) {
        TransactionOutput transaction = persistTransactionUseCase.execute(mapper.toInput(request));

        return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toDto(transaction));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public TransactionResponse update(@PathVariable UUID id, @RequestBody @Valid TransactionRequest request) {

        var transaction = updateTransactionUseCase.execute(id, mapper.toInput(request));

        return mapper.toDto(transaction);

    }


    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        deleteTransactionUseCase.execute(id);
    }
}
