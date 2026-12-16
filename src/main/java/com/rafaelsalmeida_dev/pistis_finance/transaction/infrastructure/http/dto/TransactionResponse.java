package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDate date,
        String notes,
        UUID categoryId
) {
}
