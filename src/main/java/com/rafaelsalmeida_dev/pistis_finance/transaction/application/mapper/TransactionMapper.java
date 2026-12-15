package com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.PersistTransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    PersistTransactionOutput toPersistOutput(Transaction transaction);

}
