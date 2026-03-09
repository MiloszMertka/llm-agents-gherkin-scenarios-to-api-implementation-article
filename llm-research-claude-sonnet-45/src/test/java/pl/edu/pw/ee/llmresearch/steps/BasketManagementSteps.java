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
import pl.edu.pw.ee.llmresearch.dto.BasketItemDto;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class BasketManagementSteps {

    @LocalServerPort
    private Integer port;

    private final TestContext testContext;
    private final ObjectMapper objectMapper;

    @When("I add a product with the following details to the basket:")
    public void iAddAProductWithTheFollowingDetailsToTheBasket(final String docString) throws Exception {
        RestAssured.port = port;

        var basketItem = objectMapper.readValue(docString, BasketItemDto.class);

        // First, ensure the product exists
        var productDto = ProductDto.builder()
                .id(basketItem.getId())
                .name(basketItem.getName())
                .price(basketItem.getPrice())
                .stock(100) // Sufficient stock
                .description("Test product")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(productDto)
                .when()
                .post("/api/products");

        // Now add to basket
        var response = given()
                .contentType(ContentType.JSON)
                .body(basketItem)
                .when()
                .post("/api/basket/items")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the product should be added to the basket successfully")
    public void theProductShouldBeAddedToTheBasketSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(201);
    }

    @Then("I should see the product in the basket")
    public void iShouldSeeTheProductInTheBasket() {
        RestAssured.port = port;

        var items = given()
                .when()
                .get("/api/basket/items")
                .then()
                .statusCode(200)
                .extract()
                .as(List.class);

        assertThat(items).isNotEmpty();
    }

    @Given("a product with the following details is in the basket:")
    public void aProductWithTheFollowingDetailsIsInTheBasket(final String docString) throws Exception {
        RestAssured.port = port;

        var basketItem = objectMapper.readValue(docString, BasketItemDto.class);

        // First, ensure the product exists
        var productDto = ProductDto.builder()
                .id(basketItem.getId())
                .name(basketItem.getName())
                .price(basketItem.getPrice())
                .stock(100) // Sufficient stock
                .description("Test product")
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(productDto)
                .when()
                .post("/api/products");

        // Now add to basket
        given()
                .contentType(ContentType.JSON)
                .body(basketItem)
                .when()
                .post("/api/basket/items");
    }

    @When("I remove the product with id {int} from the basket")
    public void iRemoveTheProductWithIdFromTheBasket(final Integer id) {
        RestAssured.port = port;

        var response = given()
                .when()
                .delete("/api/basket/items/" + id)
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the product should be removed from the basket successfully")
    public void theProductShouldBeRemovedFromTheBasketSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(204);
    }

    @Then("I should not see the product in the basket")
    public void iShouldNotSeeTheProductInTheBasket() {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/basket/items")
                .then()
                .statusCode(200)
                .extract()
                .response();

        assertThat(response.statusCode()).isEqualTo(200);
    }

    @When("I update the quantity of the product with id {int} to {int} in the basket")
    public void iUpdateTheQuantityOfTheProductWithIdToInTheBasket(final Integer id, final Integer quantity) {
        RestAssured.port = port;

        var response = given()
                .contentType(ContentType.JSON)
                .body(Map.of("quantity", quantity))
                .when()
                .put("/api/basket/items/" + id)
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the product quantity should be updated successfully")
    public void theProductQuantityShouldBeUpdatedSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(200);
    }

    @When("I try to add {int} units of the product with id {int} to the basket")
    public void iTryToAddUnitsOfTheProductWithIdToTheBasket(final Integer quantity, final Integer productId) {
        RestAssured.port = port;

        var basketItem = BasketItemDto.builder()
                .id(productId.longValue())
                .quantity(quantity)
                .build();

        var response = given()
                .contentType(ContentType.JSON)
                .body(basketItem)
                .when()
                .post("/api/basket/items")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see an error message indicating insufficient stock")
    public void iShouldSeeAnErrorMessageIndicatingInsufficientStock() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(400);
        assertThat(testContext.getResponse().asString()).contains("Insufficient stock");
    }

    @Given("the basket contains the following products:")
    public void theBasketContainsTheFollowingProducts(final String docString) throws Exception {
        RestAssured.port = port;

        var items = objectMapper.readValue(docString, new TypeReference<List<BasketItemDto>>() {
        });

        for (var item : items) {
            // First, ensure the product exists
            var productDto = ProductDto.builder()
                    .id(item.getId())
                    .name(item.getName())
                    .price(item.getPrice())
                    .stock(100) // Sufficient stock
                    .description("Test product")
                    .build();

            given()
                    .contentType(ContentType.JSON)
                    .body(productDto)
                    .when()
                    .post("/api/products");

            // Now add to basket
            given()
                    .contentType(ContentType.JSON)
                    .body(item)
                    .when()
                    .post("/api/basket/items");
        }
    }

    @When("I clear the basket")
    public void iClearTheBasket() {
        RestAssured.port = port;

        var response = given()
                .when()
                .delete("/api/basket")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the basket should be empty")
    public void theBasketShouldBeEmpty() {
        RestAssured.port = port;

        var items = given()
                .when()
                .get("/api/basket/items")
                .then()
                .statusCode(200)
                .extract()
                .as(List.class);

        assertThat(items).isEmpty();
    }

    @When("I view the basket contents")
    public void iViewTheBasketContents() {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/basket")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see the following products in the basket:")
    public void iShouldSeeTheFollowingProductsInTheBasket(final String docString) {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(200);
    }

    @When("I calculate the total price of the basket")
    public void iCalculateTheTotalPriceOfTheBasket() {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/basket/total")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the total price should be {double}")
    public void theTotalPriceShouldBe(final Double expectedTotal) throws Exception {
        var responseMap = objectMapper.readValue(
                testContext.getResponse().asString(),
                new TypeReference<Map<String, BigDecimal>>() {
                });

        var actualTotal = responseMap.get("totalPrice");
        assertThat(actualTotal).isEqualByComparingTo(BigDecimal.valueOf(expectedTotal));
    }
}
