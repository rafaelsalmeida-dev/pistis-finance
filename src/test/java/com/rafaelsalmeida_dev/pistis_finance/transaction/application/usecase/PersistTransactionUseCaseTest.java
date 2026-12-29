package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.category.domain.Category;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.exception.CategoryNotFoundException;
import com.rafaelsalmeida_dev.pistis_finance.category.domain.repository.CategoryRepository;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.input.TransactionInput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class PersistTransactionUseCaseTest {
    @Mock TransactionRepository transactionRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock TransactionMapper mapper;
    @InjectMocks PersistTransactionUseCase useCase;

    @Test
    void createsExpenseAndMapsSavedTransaction() {
        UUID categoryId = UUID.randomUUID();
        Category category = new Category(categoryId, "Food", "Groceries", java.time.LocalDateTime.now(), true);
        TransactionInput input = new TransactionInput("Lunch", new BigDecimal("25.50"),
                TransactionType.EXPENSE, LocalDate.now().minusDays(1), "Team", categoryId);
        Transaction saved = new Transaction("Lunch", input.amount(), input.type(),
                input.date(), input.notes(), categoryId);
        TransactionOutput output = new TransactionOutput(saved.getId(), "Lunch", new BigDecimal("25.50"),
                TransactionType.EXPENSE, input.date(), "Team", categoryId);
        when(categoryRepository.findByIdAndActivatedTrue(categoryId)).thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(saved);
        when(mapper.toOutput(saved)).thenReturn(output);

        assertThat(useCase.execute(input)).isEqualTo(output);
        ArgumentCaptor<Transaction> captor = ArgumentCaptor.forClass(Transaction.class);
        verify(categoryRepository).findByIdAndActivatedTrue(categoryId);
        verify(transactionRepository).save(captor.capture());
        assertThat(captor.getValue().getCategoryId()).isEqualTo(categoryId);
        assertThat(captor.getValue().getType()).isEqualTo(TransactionType.EXPENSE);
    }

    @Test
    void createsIncomeTransaction() {
        UUID categoryId = UUID.randomUUID();
        Category category = new Category(categoryId, "Salary", null, java.time.LocalDateTime.now(), true);
        TransactionInput input = new TransactionInput("Salary", new BigDecimal("5000"),
                TransactionType.INCOME, LocalDate.now(), null, categoryId);
        Transaction saved = new Transaction(input.description(), input.amount(), input.type(),
                input.date(), input.notes(), categoryId);
        when(categoryRepository.findByIdAndActivatedTrue(categoryId)).thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(saved);
        when(mapper.toOutput(saved)).thenReturn(new TransactionOutput(saved.getId(), "Salary",
                new BigDecimal("5000"), TransactionType.INCOME, input.date(), null, categoryId));

        assertThat(useCase.execute(input).type()).isEqualTo(TransactionType.INCOME);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void rejectsMissingOrInactiveCategoryWithoutSaving() {
        UUID categoryId = UUID.randomUUID();
        TransactionInput input = new TransactionInput("Lunch", BigDecimal.TEN, TransactionType.EXPENSE,
                LocalDate.now(), null, categoryId);
        when(categoryRepository.findByIdAndActivatedTrue(categoryId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(input)).isInstanceOf(CategoryNotFoundException.class);
        verify(transactionRepository, never()).save(any());
        verifyNoInteractions(mapper);
    }
}
