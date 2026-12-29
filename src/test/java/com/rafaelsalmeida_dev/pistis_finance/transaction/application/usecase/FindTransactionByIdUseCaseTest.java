package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.exception.TransactionNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FindTransactionByIdUseCaseTest {
    @Mock TransactionRepository repository;
    @Mock TransactionMapper mapper;
    @InjectMocks FindTransactionByIdUseCase useCase;

    @Test
    void findsExistingTransaction() {
        UUID id = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        Transaction transaction = new Transaction(id, "Lunch", BigDecimal.TEN, TransactionType.EXPENSE,
                LocalDate.now(), null, categoryId);
        TransactionOutput output = new TransactionOutput(id, "Lunch", BigDecimal.TEN,
                TransactionType.EXPENSE, LocalDate.now(), null, categoryId);
        when(repository.findById(id)).thenReturn(Optional.of(transaction));
        when(mapper.toOutput(transaction)).thenReturn(output);

        assertThat(useCase.execute(id)).isEqualTo(output);
        verify(repository).findById(id);
        verify(mapper).toOutput(transaction);
    }

    @Test
    void throwsWithoutMappingWhenTransactionIsMissing() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(id)).isInstanceOf(TransactionNotFoundException.class);
        verify(repository).findById(id);
        verifyNoInteractions(mapper);
    }
}
