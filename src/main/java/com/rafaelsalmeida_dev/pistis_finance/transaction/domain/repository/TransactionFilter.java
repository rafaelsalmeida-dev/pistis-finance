package com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.time.LocalDate;
import java.util.UUID;

public record TransactionFilter(TransactionType type, UUID categoryId,
                                LocalDate startDate, LocalDate endDate) {}