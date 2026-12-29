package com.rafaelsalmeida_dev.pistis_finance.category.integration;

import com.rafaelsalmeida_dev.pistis_finance.TestcontainersConfiguration;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.entity.CategoryEntity;
import com.rafaelsalmeida_dev.pistis_finance.category.infrastructure.persistence.repository.CategoryEntityRepository;
import io.restassured.RestAssured;
import io.restassured.path.json.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.hamcrest.Matchers.*;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CategoryIntegrationIT {

    @LocalServerPort
    int port;

    @Autowired
    JdbcTemplate jdbcTemplate;

    @Autowired
    CategoryEntityRepository categoryRepository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        jdbcTemplate.execute("DELETE FROM tb_transactions");
        jdbcTemplate.execute("DELETE FROM tb_categories");
    }

    @Test
    void createsCategoryPersistsItAndReturnsCreated() {
        String body = given()
                .contentType("application/json")
                .body(Map.of("name", "Food", "description", "Groceries"))
                .when().post("/api/v1/categories")
                .then().statusCode(201)
                .body("id", notNullValue())
                .body("name", equalTo("Food"))
                .body("description", equalTo("Groceries"))
                .extract().asString();

        UUID id = UUID.fromString(JsonPath.from(body).getString("id"));
        assertThatCategoryExistsAndIsActive(id, "Food", "Groceries");
    }

    @Test
    void rejectsMissingBlankAndOversizedNames() {
        given().contentType("application/json").body(Map.of("description", "No name"))
                .when().post("/api/v1/categories").then().statusCode(400);
        given().contentType("application/json").body(Map.of("name", " "))
                .when().post("/api/v1/categories").then().statusCode(400);
        given().contentType("application/json").body(Map.of("name", "x".repeat(101)))
                .when().post("/api/v1/categories").then().statusCode(400);
    }

    @Test
    void descriptionIsOptionalAndMayBeNull() {
        given().contentType("application/json").body(Map.of("name", "Optional"))
                .when().post("/api/v1/categories").then().statusCode(201);
        given().contentType("application/json").body(Map.of("name", "Null", "description", ""))
                .when().post("/api/v1/categories").then().statusCode(201);
    }

    @Test
    void listsOnlyActiveCategoriesAndSupportsFindById() {
        UUID activeId = createCategoryEntity("Food", "Groceries", true).getId();
        UUID inactiveId = createCategoryEntity("Old", "Inactive", false).getId();

        given().get("/api/v1/categories").then().statusCode(200)
                .body("size()", equalTo(1))
                .body("[0].id", equalTo(activeId.toString()));
        given().get("/api/v1/categories/{id}", activeId).then().statusCode(200)
                .body("id", equalTo(activeId.toString()))
                .body("name", equalTo("Food"));
        given().get("/api/v1/categories/{id}", inactiveId).then().statusCode(200)
                .body("id", equalTo(inactiveId.toString()));
        given().get("/api/v1/categories/{id}", UUID.randomUUID()).then().statusCode(404);
        given().get("/api/v1/categories/not-a-uuid").then().statusCode(400);
    }

    @Test
    void updatesActiveCategoryAndPersistsChanges() {
        UUID id = createCategoryEntity("Old", "Old description", true).getId();

        given().contentType("application/json")
                .body(Map.of("name", "New", "description", "New description"))
                .put("/api/v1/categories/{id}", id)
                .then().statusCode(200)
                .body("name", equalTo("New"))
                .body("description", equalTo("New description"));

        CategoryEntity persisted = categoryRepository.findById(id).orElseThrow();
        assertThat(persisted.getName()).isEqualTo("New");
        assertThat(persisted.getDescription()).isEqualTo("New description");
    }

    @Test
    void rejectsUpdateOfInactiveOrMissingCategoryAndKeepsDataValid() {
        UUID inactiveId = createCategoryEntity("Inactive", "Keep", false).getId();

        given().contentType("application/json").body(Map.of("name", "Changed"))
                .put("/api/v1/categories/{id}", inactiveId).then().statusCode(404);
        given().contentType("application/json").body(Map.of("name", "Missing"))
                .put("/api/v1/categories/{id}", UUID.randomUUID()).then().statusCode(404);
        given().contentType("application/json").body(Map.of("name", " "))
                .put("/api/v1/categories/{id}", inactiveId).then().statusCode(400);

        CategoryEntity persisted = categoryRepository.findById(inactiveId).orElseThrow();
        assertThat(persisted.getName()).isEqualTo("Inactive");
    }

    @Test
    void logicallyDeactivatesAndReactivatesCategory() {
        UUID id = createCategoryEntity("Food", "Groceries", true).getId();

        given().delete("/api/v1/categories/{id}", id).then().statusCode(200);
        assertThat(categoryRepository.findById(id).orElseThrow().isActivated()).isFalse();

        given().patch("/api/v1/categories/{id}/activate", id).then().statusCode(200);
       assertThat(categoryRepository.findById(id).orElseThrow().isActivated()).isTrue();

        given().delete("/api/v1/categories/{id}", UUID.randomUUID()).then().statusCode(404);
        given().delete("/api/v1/categories/not-a-uuid").then().statusCode(400);
    }

    private CategoryEntity createCategoryEntity(String name, String description, boolean activated) {
        CategoryEntity entity = new CategoryEntity();
        entity.setId(UUID.randomUUID());
        entity.setName(name);
        entity.setDescription(description);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setActivated(activated);
        return categoryRepository.save(entity);
    }

    private void assertThatCategoryExistsAndIsActive(UUID id, String name, String description) {
        CategoryEntity entity = categoryRepository.findById(id).orElseThrow();
        assertThat(entity.getName()).isEqualTo(name);
        assertThat(entity.getDescription()).isEqualTo(description);
        assertThat(entity.isActivated()).isTrue();
    }
}
