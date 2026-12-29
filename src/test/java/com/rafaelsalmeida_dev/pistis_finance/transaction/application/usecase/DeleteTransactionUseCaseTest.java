package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteTransactionUseCaseTest {
    @Mock TransactionRepository repository;
    @InjectMocks DeleteTransactionUseCase useCase;

    @Test
    void deletesExistingTransaction() {
        UUID id = UUID.randomUUID();
        Transaction transaction = new Transaction(id, "Lunch", BigDecimal.TEN, TransactionType.EXPENSE,
                LocalDate.now(), null, UUID.randomUUID());
        when(repository.findById(id)).thenReturn(Optional.of(transaction));

        useCase.execute(id);

        verify(repository).delete(transaction);
    }

    @Test
    void throwsAndDoesNotDeleteMissingTransaction() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(id)).isInstanceOf(TransactionNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}
