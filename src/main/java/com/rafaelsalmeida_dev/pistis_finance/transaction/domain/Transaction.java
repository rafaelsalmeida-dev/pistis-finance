package com.rafaelsalmeida_dev.pistis_finance.transaction.domain;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Transaction {

    private UUID id;
    private String description;
    private BigDecimal amount;
    private TransactionType type;
    private LocalDate date;
    private String notes;
    private UUID categoryId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Transaction(String description, BigDecimal amount, TransactionType type, LocalDate date, String notes, UUID categoryId) {

        validate(description, amount, type, date, categoryId);

        this.id = UUID.randomUUID();
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.date = date;
        this.notes = notes;
        this.categoryId = categoryId;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public Transaction(UUID id, String description, BigDecimal amount, TransactionType type, LocalDate date, String notes, UUID categoryId) {

        validate(description, amount, type, date, categoryId);

        this.id = Objects.requireNonNull(id);
        this.description = description;
        this.amount = amount;
        this.type = type;
        this.date = date;
        this.notes = notes;
        this.categoryId = categoryId;
    }

    public void update(String description,
                       BigDecimal amount,
                       TransactionType type,
                       LocalDate date,
                       String notes,
                       UUID categoryId) {

        validate(description, amount, type, date, categoryId);

        this.description = description;
        this.amount = amount;
        this.type = type;
        this.date = date;
        this.notes = notes;
        this.categoryId = categoryId;
        this.updatedAt = LocalDateTime.now();

    }

    public UUID getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public TransactionType getType() {
        return type;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(id, that.id) && Objects.equals(description, that.description) && Objects.equals(amount, that.amount) && Objects.equals(type, that.type) && Objects.equals(date, that.date) && Objects.equals(notes, that.notes) && Objects.equals(categoryId, that.categoryId) && Objects.equals(createdAt, that.createdAt) && Objects.equals(updatedAt, that.updatedAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, description, amount, type, date, notes, categoryId, createdAt, updatedAt);
    }

    private void validate(
            String description,
            BigDecimal amount,
            TransactionType type,
            LocalDate date,
            UUID categoryId
    ) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException(
                    "Description cannot be empty"
            );
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }

        if (type == null || date == null || categoryId == null) {
            throw new IllegalArgumentException(
                    "Required transaction fields cannot be null"
            );
        }

        if (type != TransactionType.EXPENSE &&
                type != TransactionType.INCOME) {
            throw new IllegalArgumentException("Invalid transaction type!");
        }
    }
}
