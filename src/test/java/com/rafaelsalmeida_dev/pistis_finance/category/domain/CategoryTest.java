package com.rafaelsalmeida_dev.pistis_finance.category.domain;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CategoryTest {

    @Test
    void createsCategoryWithValidInitialValues() {
        Category category = new Category("Food", "Groceries");

        assertThat(category.getId()).isNotNull();
        assertThat(category.getName()).isEqualTo("Food");
        assertThat(category.getDescription()).isEqualTo("Groceries");
        assertThat(category.getCreatedAt()).isNotNull();
        assertThat(category.isActivated()).isTrue();
    }

    @Test
    void createsCategoryWithExplicitValues() {
        UUID id = UUID.randomUUID();
        Category category = new Category(id, "Food", "Groceries", java.time.LocalDateTime.now(), false);

        assertThat(category.getId()).isEqualTo(id);
        assertThat(category.isActivated()).isFalse();
    }

    @Test
    void updatesNameAndDescription() {
        Category category = new Category("Old", "Old description");

        category.update("New", "New description");

        assertThat(category.getName()).isEqualTo("New");
        assertThat(category.getDescription()).isEqualTo("New description");
    }

    @Test
    void deactivatesAndActivatesCategory() {
        Category category = new Category("Food", "Groceries");

        category.deactivate();
        assertThat(category.isActivated()).isFalse();

        category.activate();
        assertThat(category.isActivated()).isTrue();
    }

    @Test
    void rejectsDeactivatingAlreadyDeactivatedCategory() {
        Category category = new Category("Food", "Groceries");
        category.deactivate();

        assertThatThrownBy(category::deactivate)
                .isInstanceOf(RuntimeException.class)
                .hasMessage("This category is already deactivated");
    }

    @Test
    void rejectsActivatingAlreadyActiveCategory() {
        Category category = new Category("Food", "Groceries");

        assertThatThrownBy(category::activate)
                .isInstanceOf(RuntimeException.class)
                .hasMessage("This category is already activated");
    }
}
