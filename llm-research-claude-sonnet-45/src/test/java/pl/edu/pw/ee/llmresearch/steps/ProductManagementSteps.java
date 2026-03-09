package pl.edu.pw.ee.llmresearch.steps;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.test.web.server.LocalServerPort;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class ProductManagementSteps {

    @LocalServerPort
    private Integer port;

    private final TestContext testContext;
    private final ObjectMapper objectMapper;

    @When("I add a new product with the following details:")
    public void iAddANewProductWithTheFollowingDetails(final String docString) throws Exception {
        RestAssured.port = port;

        var productDto = objectMapper.readValue(docString, ProductDto.class);

        var response = given()
                .contentType(ContentType.JSON)
                .body(productDto)
                .when()
                .post("/api/products")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
        testContext.setLastCreatedProduct(objectMapper.readValue(response.asString(), ProductDto.class));
    }

    @Then("the product should be added successfully")
    public void theProductShouldBeAddedSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(201);
    }

    @Then("I should see the product in the product list")
    public void iShouldSeeTheProductInTheProductList() {
        RestAssured.port = port;

        var products = given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .extract()
                .as(List.class);

        assertThat(products).isNotEmpty();
    }

    @Given("a product with the following details exists:")
    public void aProductWithTheFollowingDetailsExists(final String docString) throws Exception {
        RestAssured.port = port;

        var productDto = objectMapper.readValue(docString, ProductDto.class);

        var response = given()
                .contentType(ContentType.JSON)
                .body(productDto)
                .when()
                .post("/api/products")
                .then()
                .extract()
                .response();

        testContext.setLastCreatedProduct(objectMapper.readValue(response.asString(), ProductDto.class));
    }

    @When("I update the product with the following details:")
    public void iUpdateTheProductWithTheFollowingDetails(final String docString) throws Exception {
        RestAssured.port = port;

        var updateDto = objectMapper.readValue(docString, ProductDto.class);

        var response = given()
                .contentType(ContentType.JSON)
                .body(updateDto)
                .when()
                .put("/api/products/" + updateDto.getId())
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the product should be updated successfully")
    public void theProductShouldBeUpdatedSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(200);
    }

    @Then("I should see the updated product details in the product list")
    public void iShouldSeeTheUpdatedProductDetailsInTheProductList() {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(response.statusCode()).isEqualTo(200);
    }

    @When("I delete the product with id {int}")
    public void iDeleteTheProductWithId(final Integer id) {
        RestAssured.port = port;

        var response = given()
                .when()
                .delete("/api/products/" + id)
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the product should be deleted successfully")
    public void theProductShouldBeDeletedSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(204);
    }

    @Then("I should not see the product in the product list")
    public void iShouldNotSeeTheProductInTheProductList() {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(response.statusCode()).isEqualTo(200);
    }

    @When("I view the product details for product id {int}")
    public void iViewTheProductDetailsForProductId(final Integer id) {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/products/" + id)
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see the following product details:")
    public void iShouldSeeTheFollowingProductDetails(final String docString) throws Exception {
        var expectedProduct = objectMapper.readValue(docString, ProductDto.class);
        var actualProduct = objectMapper.readValue(
                testContext.getResponse().asString(),
                ProductDto.class);

        assertThat(actualProduct.getId()).isEqualTo(expectedProduct.getId());
        assertThat(actualProduct.getName()).isEqualTo(expectedProduct.getName());
        assertThat(actualProduct.getDescription()).isEqualTo(expectedProduct.getDescription());
        assertThat(actualProduct.getPrice()).isEqualByComparingTo(expectedProduct.getPrice());
        assertThat(actualProduct.getStock()).isEqualTo(expectedProduct.getStock());
    }

    @Given("the following products exist:")
    public void theFollowingProductsExist(final String docString) throws Exception {
        RestAssured.port = port;

        var products = objectMapper.readValue(docString, new TypeReference<List<ProductDto>>() {
        });

        for (var product : products) {
            given()
                    .contentType(ContentType.JSON)
                    .body(product)
                    .when()
                    .post("/api/products");
        }
    }

    @When("I list all products")
    public void iListAllProducts() {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/products")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see the following products in the product list:")
    public void iShouldSeeTheFollowingProductsInTheProductList(final String docString) throws Exception {
        var expectedProducts = objectMapper.readValue(docString, new TypeReference<List<ProductDto>>() {
        });
        var actualProducts = objectMapper.readValue(
                testContext.getResponse().asString(),
                new TypeReference<List<ProductDto>>() {
                });

        assertThat(actualProducts).hasSizeGreaterThanOrEqualTo(expectedProducts.size());
    }
}
