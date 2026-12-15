package com.rafaelsalmeida_dev.pistis_finance.category.application.output;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

public record CategoryOutput(
        String name,
        String description
) {
}
