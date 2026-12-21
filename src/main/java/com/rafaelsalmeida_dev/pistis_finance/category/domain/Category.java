package com.rafaelsalmeida_dev.pistis_finance.category.domain;

import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Category {

    private UUID id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private boolean activated;

    public Category(UUID id, String name, String description, LocalDateTime createdAt, boolean activated) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.createdAt = createdAt;
        this.activated = activated;
    }

    public Category(String name, String description) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.activated = true;
    }

    public void deactivate() {

        if(!this.activated) throw new RuntimeException("This category is already deactivated");

        this.activated = false;

    }

    public void activate() {
        if(this.activated) throw new RuntimeException("This category is already activated");

        this.activated = true;
    }

    public void update(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isActivated() {
        return activated;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Category category = (Category) o;
        return activated == category.activated && Objects.equals(id, category.id) && Objects.equals(name, category.name) && Objects.equals(description, category.description) && Objects.equals(createdAt, category.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, description, createdAt, activated);
    }
}
