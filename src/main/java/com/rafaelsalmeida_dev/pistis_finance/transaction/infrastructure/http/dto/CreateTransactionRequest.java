package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateTransactionRequest(
        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description,

        @NotNull(message = "Amount is required")
        @Positive(message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @NotNull(message = "Date is required")
        @PastOrPresent(message = "Date cannot be in the future")
        LocalDate date,

        @Size(max = 255, message = "Notes must not exceed 500 characters")
        String notes,

        @NotNull(message = "Category ID is required")
        UUID categoryId
) {
}
