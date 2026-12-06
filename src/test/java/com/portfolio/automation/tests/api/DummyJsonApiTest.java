package com.portfolio.automation.tests.api;

import com.portfolio.automation.tests.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;
import static org.testng.Assert.assertTrue;

public class DummyJsonApiTest extends ApiBaseTest {
    @Test(description = "A product can be retrieved and its response contract is validated")
    public void getProductReturnsExpectedFields() {
        Response response = given()
                .spec(requestSpecification)
                .pathParam("productId", 1)
        .when()
                .get("/products/{productId}");

        response.then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("title", not(emptyOrNullString()));
        assertTrue(response.jsonPath().getFloat("price") > 0, "A product should have a positive price.");
    }

    @Test(description = "Product search accepts a query parameter and returns matching results")
    public void searchProductsReturnsResults() {
        given()
                .spec(requestSpecification)
                .queryParam("q", "phone")
        .when()
                .get("/products/search")
        .then()
                .statusCode(200)
                .body("products.size()", greaterThan(0))
                .body("products[0].id", greaterThan(0))
                .body("products[0].title", not(emptyOrNullString()));
    }

    @Test(description = "A product can be submitted and the response is checked")
    public void addProductReturnsCreatedPayload() {
        String title = "Portfolio test product";
        Response response = given()
                .spec(requestSpecification)
                .body(Map.of("title", title, "price", 19.99))
        .when()
                .post("/products/add");

        response.then()
                .statusCode(201)
                .body("id", greaterThan(0))
                .body("title", equalTo(title));
    }

    @Test(description = "A product update returns the requested field values")
    public void updateProductReturnsUpdatedPayload() {
        String updatedTitle = "Updated portfolio product";

        given()
                .spec(requestSpecification)
                .pathParam("productId", 1)
                .body(Map.of("title", updatedTitle))
        .when()
                .put("/products/{productId}")
        .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("title", equalTo(updatedTitle));
    }

    @Test(description = "A product delete request returns a deletion confirmation")
    public void deleteProductReturnsDeletionConfirmation() {
        given()
                .spec(requestSpecification)
                .pathParam("productId", 1)
        .when()
                .delete("/products/{productId}")
        .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("isDeleted", equalTo(true));
    }
}
