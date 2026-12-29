package com.rafaelsalmeida_dev.pistis_finance.transaction.domain;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTest {

    private Transaction validTransaction() {
        return new Transaction("Lunch", new BigDecimal("25.50"), TransactionType.EXPENSE,
                LocalDate.now().minusDays(1), "Team lunch", UUID.randomUUID());
    }

    @Test
    void createsValidTransactionWithInitialValues() {
        Transaction transaction = validTransaction();

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getDescription()).isEqualTo("Lunch");
        assertThat(transaction.getAmount()).isEqualByComparingTo("25.50");
        assertThat(transaction.getType()).isEqualTo(TransactionType.EXPENSE);
        assertThat(transaction.getDate()).isEqualTo(LocalDate.now().minusDays(1));
        assertThat(transaction.getNotes()).isEqualTo("Team lunch");
        assertThat(transaction.getCategoryId()).isNotNull();
        assertThat(transaction.getCreatedAt()).isNotNull();
    }

    @Test
    void updatesEveryField() {
        Transaction transaction = validTransaction();
        UUID categoryId = UUID.randomUUID();

        transaction.update("Salary", new BigDecimal("5000"), TransactionType.INCOME,
                LocalDate.now().minusMonths(1), "Monthly salary", categoryId);

        assertThat(transaction.getDescription()).isEqualTo("Salary");
        assertThat(transaction.getAmount()).isEqualByComparingTo("5000");
        assertThat(transaction.getType()).isEqualTo(TransactionType.INCOME);
        assertThat(transaction.getDate()).isEqualTo(LocalDate.now().minusMonths(1));
        assertThat(transaction.getNotes()).isEqualTo("Monthly salary");
        assertThat(transaction.getCategoryId()).isEqualTo(categoryId);
        assertThat(transaction.getUpdatedAt()).isNotNull();
    }

    @Test
    void rejectsBlankDescription() {
        assertThatThrownBy(() -> new Transaction(" ", BigDecimal.ONE, TransactionType.EXPENSE,
                LocalDate.now(), null, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Description cannot be empty");
    }

    @Test
    void rejectsNullZeroAndNegativeAmounts() {
        for (BigDecimal amount : new BigDecimal[]{null, BigDecimal.ZERO, new BigDecimal("-1")}) {
            assertThatThrownBy(() -> new Transaction("Lunch", amount, TransactionType.EXPENSE,
                    LocalDate.now(), null, UUID.randomUUID()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Amount must be greater than zero");
        }
    }

    @Test
    void rejectsNullRequiredFields() {
        assertThatThrownBy(() -> new Transaction("Lunch", BigDecimal.ONE, null,
                LocalDate.now(), null, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Transaction("Lunch", BigDecimal.ONE, TransactionType.EXPENSE,
                null, null, UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Transaction("Lunch", BigDecimal.ONE, TransactionType.EXPENSE,
                LocalDate.now(), null, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
