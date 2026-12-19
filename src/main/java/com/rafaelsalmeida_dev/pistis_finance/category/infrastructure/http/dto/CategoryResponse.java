package com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.http.dto;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        String description
) {
}
