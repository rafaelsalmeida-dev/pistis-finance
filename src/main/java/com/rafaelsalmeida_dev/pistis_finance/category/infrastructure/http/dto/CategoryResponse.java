package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

public record CategoryResponse(
        String name,
        String description
) {
}
