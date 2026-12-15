package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.mapper;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.input.PersistTransactionInput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.PersistTransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.CreateTransactionRequest;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.CreateTransactionResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TransactionRequestMapper {

    PersistTransactionInput toInput(CreateTransactionRequest request);
    CreateTransactionResponse toDto(PersistTransactionOutput output);

}
