package com.rafaelsalmeida_dev.pistis_finance.category.application.output;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.util.UUID;

public record CategoryOutput(
        UUID id,
        String name,
        String description
) {
}
