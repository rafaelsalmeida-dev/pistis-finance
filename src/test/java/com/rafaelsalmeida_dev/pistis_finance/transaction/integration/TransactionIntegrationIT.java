package com.rafaelsalmeida_dev.pistis_finance.transaction.integration;

import com.rafaelsalmeida_dev.pistis_finance.TestcontainersConfiguration;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.entity.CategoryEntity;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.repository.CategoryEntityRepository;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.entity.TransactionEntity;
import com.rafaelsalmeida_dev.pistis_finance.transaction.infrastructure.persistence.repository.TransactionEntityRepository;
import com.rafaelsalmeida_dev.pistis_finance.transaction.domain.enums.TransactionType;
import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.hamcrest.Matchers.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class TransactionIntegrationIT {

    @LocalServerPort
    int port;

    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired CategoryEntityRepository categoryRepository;
    @Autowired TransactionEntityRepository transactionRepository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        jdbcTemplate.execute("DELETE FROM tb_transactions");
        jdbcTemplate.execute("DELETE FROM tb_categories");
    }

    @Test
    void createsExpenseAndPersistsCategoryAssociation() {
        UUID categoryId = createCategory("Food", true).getId();
        Map<String, Object> body = Map.of(
                "description", "Lunch",
                "amount", 25.50,
                "type", "EXPENSE",
                "date", LocalDate.now().minusDays(1).toString(),
                "categoryId", categoryId.toString()
        );

        String response = given().contentType("application/json").body(body)
                .post("/api/v1/transactions")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("description", equalTo("Lunch"))
                .body("amount", equalTo(25.50f))
                .body("type", equalTo("EXPENSE"))
                .body("categoryId", equalTo(categoryId.toString()))
                .extract().asString();

        UUID id = UUID.fromString(JsonPath.from(response).getString("id"));
        TransactionEntity persisted = transactionRepository.findById(id).orElseThrow();
        assertThat(persisted.getCategory().getId()).isEqualTo(categoryId);
        assertThat(persisted.getAmount()).isEqualByComparingTo("25.50");
    }

    @Test
    void createsIncomeAndAllowsOptionalNotes() {
        UUID categoryId = createCategory("Salary", true).getId();
        Map<String, Object> body = Map.of(
                "description", "January salary",
                "amount", 5000,
                "type", "INCOME",
                "date", LocalDate.now().toString(),
                "categoryId", categoryId.toString()
        );

        given().contentType("application/json").body(body)
                .post("/api/v1/transactions")
                .then().statusCode(201)
                .body("type", equalTo("INCOME"));
    }

    @Test
    void rejectsInvalidRequestAndDoesNotPersist() {
        UUID categoryId = createCategory("Food", true).getId();
        Map<String, Object> missingDescription = Map.of(
                "amount", 10,
                "type", "EXPENSE",
                "date", LocalDate.now().toString(),
                "categoryId", categoryId.toString()
        );
        given().contentType("application/json").body(missingDescription)
                .post("/api/v1/transactions").then().statusCode(400);

        Map<String, Object> zeroAmount = Map.of(
                "description", "Lunch",
                "amount", 0,
                "type", "EXPENSE",
                "date", LocalDate.now().toString(),
                "categoryId", categoryId.toString()
        );
        given().contentType("application/json").body(zeroAmount)
                .post("/api/v1/transactions").then().statusCode(400);

        Map<String, Object> futureDate = Map.of(
                "description", "Lunch",
                "amount", 10,
                "type", "EXPENSE",
                "date", LocalDate.now().plusDays(1).toString(),
                "categoryId", categoryId.toString()
        );
        given().contentType("application/json").body(futureDate)
                .post("/api/v1/transactions").then().statusCode(400);

        assertThat(transactionRepository.count()).isZero();
    }

    @Test
    void rejectsMissingAndDeactivatedCategories() {
        UUID missingId = UUID.randomUUID();
        UUID inactiveId = createCategory("Inactive", false).getId();

        given().contentType("application/json").body(validBody(missingId))
                .post("/api/v1/transactions").then().statusCode(404);
        given().contentType("application/json").body(validBody(inactiveId))
                .post("/api/v1/transactions").then().statusCode(404);
        assertThat(transactionRepository.count()).isZero();
    }

    @Test
    void findsUpdatesListsFiltersAndDeletesTransactions() {
        UUID food = createCategory("Food", true).getId();
        UUID salary = createCategory("Salary", true).getId();
        UUID expenseId = createTransactionEntity("Lunch", new BigDecimal("25.50"),
                TransactionType.EXPENSE, LocalDate.now().minusDays(2), food);
        UUID incomeId = createTransactionEntity("Salary", new BigDecimal("5000"),
                TransactionType.INCOME, LocalDate.now().minusDays(1), salary);

        given().get("/api/v1/transactions/{id}", expenseId).then().statusCode(200)
                .body("description", equalTo("Lunch"))
                .body("categoryId", equalTo(food.toString()));
        given().get("/api/v1/transactions/{id}", UUID.randomUUID()).then().statusCode(404);
        given().get("/api/v1/transactions/not-a-uuid").then().statusCode(400);

        given().get("/api/v1/transactions")
                .then().statusCode(200)
                .body("totalElements", equalTo(2))
                .body("content.size()", equalTo(2));
        given().get("/api/v1/transactions?type=EXPENSE&categoryId={id}", food)
                .then().statusCode(200)
                .body("totalElements", equalTo(1))
                .body("content[0].type", equalTo("EXPENSE"));
        given().get("/api/v1/transactions?startDate={start}&endDate={end}",
                        LocalDate.now().minusDays(2).toString(), LocalDate.now().minusDays(1).toString())
                .then().statusCode(200)
                .body("totalElements", equalTo(2));
        given().get("/api/v1/transactions?page=0&size=1&direction=asc")
                .then().statusCode(200)
                .body("size", equalTo(1))
                .body("totalElements", equalTo(2));
        given().get("/api/v1/transactions?page=-1").then().statusCode(400);
        given().get("/api/v1/transactions?size=0").then().statusCode(400);
        given().get("/api/v1/transactions?size=101").then().statusCode(400);

        Map<String, Object> update = Map.of(
                "description", "Updated lunch",
                "amount", 30,
                "type", "EXPENSE",
                "date", LocalDate.now().minusDays(1).toString(),
                "categoryId", salary.toString()
        );
        given().contentType("application/json").body(update)
                .put("/api/v1/transactions/{id}", expenseId)
                .then().statusCode(200)
                .body("description", equalTo("Updated lunch"))
                .body("categoryId", equalTo(salary.toString()));

        given().delete("/api/v1/transactions/{id}", incomeId).then().statusCode(200);
        assertThat(transactionRepository.findById(incomeId)).isEmpty();
        assertThat(categoryRepository.findById(salary).orElseThrow()).isNotNull();
    }

    @Test
    void categoryLifecyclePreservesTransactionsAndBlocksInactiveCategoryUsage() {
        UUID categoryId = createCategory("Food", true).getId();
        UUID transactionId = createTransactionEntity("Lunch", new BigDecimal("10"),
                TransactionType.EXPENSE, LocalDate.now(), categoryId);

        given().delete("/api/v1/categories/{id}", categoryId).then().statusCode(200);
        assertThat(transactionRepository.findById(transactionId)).isPresent();
        assertThat(categoryRepository.findById(categoryId).orElseThrow().isActivated()).isFalse();
        given().contentType("application/json").body(validBody(categoryId))
                .post("/api/v1/transactions").then().statusCode(404);

        given().patch("/api/v1/categories/{id}/activate", categoryId).then().statusCode(200);
        given().contentType("application/json").body(validBody(categoryId))
                .post("/api/v1/transactions").then().statusCode(201);
    }

    private CategoryEntity createCategory(String name, boolean active) {
        CategoryEntity entity = new CategoryEntity();
        entity.setId(UUID.randomUUID());
        entity.setName(name);
        entity.setDescription(name);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setActivated(active);
        return categoryRepository.save(entity);
    }

    private UUID createTransactionEntity(String description, BigDecimal amount,
                                         TransactionType type, LocalDate date, UUID categoryId) {
        TransactionEntity entity = new TransactionEntity();
        entity.setId(UUID.randomUUID());
        entity.setDescription(description);
        entity.setAmount(amount);
        entity.setType(type);
        entity.setDate(date);
        entity.setNotes(null);
        entity.setCategory(categoryRepository.findById(categoryId).orElseThrow());
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());
        return transactionRepository.save(entity).getId();
    }

    private Map<String, Object> validBody(UUID categoryId) {
        return Map.of(
                "description", "Lunch",
                "amount", 10,
                "type", "EXPENSE",
                "date", LocalDate.now().toString(),
                "categoryId", categoryId.toString()
        );
    }
}
