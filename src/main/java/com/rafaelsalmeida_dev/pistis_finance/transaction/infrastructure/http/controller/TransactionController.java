package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.controller;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase.*;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionFilter;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.TransactionRequest;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.TransactionResponse;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.mapper.TransactionHttpMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {

   private final PersistTransactionUseCase persistTransactionUseCase;
   private final FindAllTransactionsUseCase findAllTransactionsUseCase;
   private final FindTransactionByIdUseCase findTransactionByIdUseCase;
   private final UpdateTransactionUseCase updateTransactionUseCase;
   private final DeleteTransactionUseCase deleteTransactionUseCase;
   private final TransactionHttpMapper mapper;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase, FindAllTransactionsUseCase findAllTransactionsUseCase, FindTransactionByIdUseCase findTransactionByIdUseCase, UpdateTransactionUseCase updateTransactionUseCase, DeleteTransactionUseCase deleteTransactionUseCase, TransactionHttpMapper mapper) {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.findAllTransactionsUseCase = findAllTransactionsUseCase;
        this.findTransactionByIdUseCase = findTransactionByIdUseCase;
        this.updateTransactionUseCase = updateTransactionUseCase;
        this.deleteTransactionUseCase = deleteTransactionUseCase;
        this.mapper = mapper;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<TransactionResponse> findAll(
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "page", defaultValue = "0")  @Min(0) Integer page,
            @RequestParam(value = "size", defaultValue = "12") @Min(1) @Max(100) Integer size,
            @RequestParam(value = "direction", defaultValue = "desc") String direction) {

        var filter = new TransactionFilter(type, categoryId, startDate, endDate);
        return mapper.toPage(findAllTransactionsUseCase.execute(filter, page,size,direction));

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
