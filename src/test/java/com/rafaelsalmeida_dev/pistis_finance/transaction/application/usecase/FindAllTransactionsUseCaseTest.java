package com.rafaelsalmeida_dev.pistis_finance.transaction.application.usecase;

import com.rafaelsalmeida_dev.pistis_finance.transaction.application.mapper.TransactionMapper;
import com.rafaelsalmeida_dev.pistis_finance.transaction.application.output.TransactionOutput;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.Transaction;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.PageResult;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionFilter;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindAllTransactionsUseCaseTest {
    @Mock TransactionRepository repository;
    @Mock TransactionMapper mapper;
    @InjectMocks FindAllTransactionsUseCase useCase;

    @Test
    void forwardsFiltersPaginationAndDirectionAndMapsPage() {
        UUID categoryId = UUID.randomUUID();
        TransactionFilter filter = new TransactionFilter(TransactionType.EXPENSE, categoryId,
                LocalDate.now().minusDays(10), LocalDate.now());
        Transaction transaction = new Transaction("Lunch", BigDecimal.TEN, TransactionType.EXPENSE,
                LocalDate.now(), null, categoryId);
        PageResult<Transaction> page = new PageResult<>(List.of(transaction), 0, 5, 1, "asc");
        TransactionOutput output = new TransactionOutput(transaction.getId(), "Lunch", BigDecimal.TEN,
                TransactionType.EXPENSE, transaction.getDate(), null, categoryId);
        when(repository.findAll(filter, 0, 5, "asc")).thenReturn(page);
        when(mapper.toOutput(transaction)).thenReturn(output);

        PageResult<TransactionOutput> result = useCase.execute(filter, 0, 5, "asc");

        assertThat(result.items()).containsExactly(output);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.direction()).isEqualTo("asc");
        verify(repository).findAll(filter, 0, 5, "asc");
        verify(mapper).toOutput(transaction);
    }

    @Test
    void acceptsValidPaginationSizes() {
        TransactionFilter filter = new TransactionFilter(null, null, null, null);
        for (int size : new int[]{1, 5, 100}) {
            when(repository.findAll(filter, 0, size, "desc"))
                    .thenReturn(new PageResult<>(List.of(), 0, size, 0, "desc"));
            assertThat(useCase.execute(filter, 0, size, "desc").items()).isEmpty();
        }
    }

    @Test
    void rejectsInvalidPagination() {
        TransactionFilter filter = new TransactionFilter(null, null, null, null);
        assertThatThrownBy(() -> useCase.execute(filter, -1, 5, "desc"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.execute(filter, 0, 0, "desc"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.execute(filter, 0, -1, "desc"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> useCase.execute(filter, 0, 101, "desc"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void forwardsUnknownDirectionAndRepositoryDefinesBehavior() {
        TransactionFilter filter = new TransactionFilter(null, null, null, null);
        when(repository.findAll(filter, 0, 12, "sideways"))
                .thenReturn(new PageResult<>(List.of(), 0, 12, 0, "sideways"));

        assertThat(useCase.execute(filter, 0, 12, "sideways").direction()).isEqualTo("sideways");
    }
}
