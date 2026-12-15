package com.rafaelsalmeida_dev.pistis_finance.transaction.application.input;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PersistTransactionInput(
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDate date,
        String notes,
        UUID categoryId
) {
}
