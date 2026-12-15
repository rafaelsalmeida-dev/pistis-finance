package com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

}
