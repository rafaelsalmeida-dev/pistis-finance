package com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.mapper;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.input.PersistTransactionInput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.PageResult;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.CreateTransactionRequest;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.http.dto.TransactionResponse;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionHttpMapper {

    PersistTransactionInput toInput(CreateTransactionRequest request);
    TransactionResponse toDto(TransactionOutput output);

    default Page<TransactionResponse> toPage(PageResult<TransactionOutput> result) {
        List<TransactionResponse> items = result.items().stream()
                .map(this::toDto)
                .toList();

        return new PageImpl<>(
                items,
                PageRequest.of(result.page(), result.size()),
                result.totalElements()
        );
    }

}
