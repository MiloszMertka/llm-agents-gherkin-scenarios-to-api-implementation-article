package pl.edu.pw.ee.llmresearch.steps;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.springframework.beans.factory.annotation.Autowired;
import pl.edu.pw.ee.llmresearch.model.Product;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ProductManagementSteps {

    private Response response;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private TestContext testContext;

    @When("I add a new product with the following details:")
    public void iAddANewProductWithTheFollowingDetails(String productDetails) {
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(productDetails)
                .when()
                .post("/api/products");
        testContext.set("response", response);
    }

    @Then("the product should be added successfully")
    public void theProductShouldBeAddedSuccessfully() {
        response.then().statusCode(200);
    }

    @And("I should see the product in the product list")
    public void iShouldSeeTheProductInTheProductList() throws JsonProcessingException {
        Product addedProduct = objectMapper.readValue(response.getBody().asString(), Product.class);
        RestAssured.when()
                .get("/api/products/" + addedProduct.getId())
                .then()
                .statusCode(200)
                .body("id", equalTo(addedProduct.getId().intValue()))
                .body("name", equalTo(addedProduct.getName()));
    }

    @Given("a product with the following details exists:")
    public void aProductWithTheFollowingDetailsExists(String productDetails) {
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(productDetails)
                .when()
                .post("/api/products");
        response.then().statusCode(200);
        testContext.set("response", response);
    }

    @When("I update the product with the following details:")
    public void iUpdateTheProductWithTheFollowingDetails(String productDetails) throws JsonProcessingException {
        Product product = objectMapper.readValue(testContext.get("response", Response.class).getBody().asString(),
                Product.class);
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(productDetails)
                .when()
                .put("/api/products/" + product.getId());
        testContext.set("response", response);
    }

    @Then("the product should be updated successfully")
    public void theProductShouldBeUpdatedSuccessfully() {
        response.then().statusCode(200);
    }

    @And("I should see the updated product details in the product list")
    public void iShouldSeeTheUpdatedProductDetailsInTheProductList() throws JsonProcessingException {
        Product updatedProduct = objectMapper.readValue(response.getBody().asString(), Product.class);
        RestAssured.when()
                .get("/api/products/" + updatedProduct.getId())
                .then()
                .statusCode(200)
                .body("price", equalTo(updatedProduct.getPrice().floatValue()))
                .body("stock", equalTo(updatedProduct.getStock()));
    }

    @When("I delete the product with id {int}")
    public void iDeleteTheProductWithId(int id) {
        response = RestAssured.when().delete("/api/products/" + id);
        testContext.set("response", response);
    }

    @Then("the product should be deleted successfully")
    public void theProductShouldBeDeletedSuccessfully() {
        response.then().statusCode(204);
    }

    @And("I should not see the product in the product list")
    public void iShouldNotSeeTheProductInTheProductList() throws JsonProcessingException {
        Product product = objectMapper.readValue(testContext.get("response", Response.class).getBody().asString(),
                Product.class);
        RestAssured.when()
                .get("/api/products/" + product.getId())
                .then()
                .statusCode(404);
    }

    @When("I view the product details for product id {int}")
    public void iViewTheProductDetailsForProductId(int id) {
        response = RestAssured.when().get("/api/products/" + id);
        testContext.set("response", response);
    }

    @Then("I should see the following product details:")
    public void iShouldSeeTheFollowingProductDetails(String productDetails) throws JsonProcessingException {
        Product expectedProduct = objectMapper.readValue(productDetails, Product.class);
        response.then()
                .statusCode(200)
                .body("id", equalTo(expectedProduct.getId().intValue()))
                .body("name", equalTo(expectedProduct.getName()))
                .body("description", equalTo(expectedProduct.getDescription()))
                .body("price", equalTo(expectedProduct.getPrice().floatValue()))
                .body("stock", equalTo(expectedProduct.getStock()));
    }

    @Given("the following products exist:")
    public void theFollowingProductsExist(String productsJson) throws JsonProcessingException {
        List<Product> products = objectMapper.readValue(productsJson,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Product.class));
        for (Product product : products) {
            RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body(objectMapper.writeValueAsString(product))
                    .when()
                    .post("/api/products")
                    .then()
                    .statusCode(200);
        }
    }

    @When("I list all products")
    public void iListAllProducts() {
        response = RestAssured.when().get("/api/products");
        testContext.set("response", response);
    }

    @Then("I should see the following products in the product list:")
    public void iShouldSeeTheFollowingProductsInTheProductList(String productsJson) throws JsonProcessingException {
        List<Product> expectedProducts = objectMapper.readValue(productsJson,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Product.class));
        response.then().statusCode(200);
        List<Product> actualProducts = response.jsonPath().getList(".", Product.class);
        for (Product expectedProduct : expectedProducts) {
            assertThat(actualProducts, hasItem(
                    allOf(
                            hasProperty("name", is(expectedProduct.getName())),
                            hasProperty("description", is(expectedProduct.getDescription())))));
        }
    }
}
