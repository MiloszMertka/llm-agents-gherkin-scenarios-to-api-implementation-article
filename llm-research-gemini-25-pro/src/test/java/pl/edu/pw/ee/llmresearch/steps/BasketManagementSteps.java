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
import pl.edu.pw.ee.llmresearch.model.BasketItem;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BasketManagementSteps {

    private Response response;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private TestContext testContext;

    @When("I add a product with the following details to the basket:")
    public void iAddAProductWithTheFollowingDetailsToTheBasket(String basketItemDetails) {
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(basketItemDetails)
                .when()
                .post("/api/basket");
        testContext.set("response", response);
    }

    @Then("the product should be added to the basket successfully")
    public void theProductShouldBeAddedToTheBasketSuccessfully() {
        response.then().statusCode(200);
    }

    @And("I should see the product in the basket")
    public void iShouldSeeTheProductInTheBasket() throws JsonProcessingException {
        BasketItem addedItem = objectMapper.readValue(response.getBody().asString(), BasketItem.class);
        RestAssured.when()
                .get("/api/basket")
                .then()
                .statusCode(200)
                .body("items.id", hasItem(addedItem.getId().intValue()));
    }

    @Given("a product with the following details is in the basket:")
    public void aProductWithTheFollowingDetailsIsInTheBasket(String basketItemDetails) {
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(basketItemDetails)
                .when()
                .post("/api/basket")
                .then()
                .statusCode(200);
    }

    @When("I remove the product with id {int} from the basket")
    public void iRemoveTheProductWithIdFromTheBasket(int id) {
        response = RestAssured.when().delete("/api/basket/" + id);
        testContext.set("response", response);
    }

    @Then("the product should be removed from the basket successfully")
    public void theProductShouldBeRemovedFromTheBasketSuccessfully() {
        response.then().statusCode(200);
    }

    @And("I should not see the product in the basket")
    public void iShouldNotSeeTheProductInTheBasket() throws JsonProcessingException {
        BasketItem removedItem = objectMapper.readValue(response.getBody().asString(), BasketItem.class);
        RestAssured.when()
                .get("/api/basket")
                .then()
                .statusCode(200)
                .body("items.id", not(hasItem(removedItem.getId().intValue())));
    }

    @When("I update the quantity of the product with id {int} to {int} in the basket")
    public void iUpdateTheQuantityOfTheProductWithIdToInTheBasket(int id, int quantity) {
        response = RestAssured.given()
                .queryParam("quantity", quantity)
                .when()
                .put("/api/basket/" + id);
        testContext.set("response", response);
    }

    @Then("the product quantity should be updated successfully")
    public void theProductQuantityShouldBeUpdatedSuccessfully() {
        response.then().statusCode(200);
    }

    @When("I try to add {int} units of the product with id {int} to the basket")
    public void iTryToAddUnitsOfTheProductWithIdToTheBasket(int quantity, int id) {
        String basketItemDetails = String.format("{\"productId\": %d, \"quantity\": %d}", id, quantity);
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(basketItemDetails)
                .when()
                .post("/api/basket");
        testContext.set("response", response);
    }

    @Then("I should see an error message indicating insufficient stock")
    public void iShouldSeeAnErrorMessageIndicatingInsufficientStock() {
        response.then().statusCode(400);
    }

    @Given("the basket contains the following products:")
    public void theBasketContainsTheFollowingProducts(String basketItemsJson) throws JsonProcessingException {
        List<BasketItem> basketItems = objectMapper.readValue(basketItemsJson,
                objectMapper.getTypeFactory().constructCollectionType(List.class, BasketItem.class));
        for (BasketItem item : basketItems) {
            String basketItemDetails = String.format("{\"productId\": %d, \"quantity\": %d}", item.getId(),
                    item.getQuantity());
            RestAssured.given()
                    .contentType(ContentType.JSON)
                    .body(basketItemDetails)
                    .when()
                    .post("/api/basket")
                    .then()
                    .statusCode(200);
        }
    }

    @When("I clear the basket")
    public void iClearTheBasket() {
        response = RestAssured.when().delete("/api/basket");
        testContext.set("response", response);
    }

    @Then("the basket should be empty")
    public void theBasketShouldBeEmpty() {
        response.then().statusCode(204);
        RestAssured.when()
                .get("/api/basket")
                .then()
                .statusCode(200)
                .body("items", empty());
    }

    @When("I view the basket contents")
    public void iViewTheBasketContents() {
        response = RestAssured.when().get("/api/basket");
        testContext.set("response", response);
    }

    @Then("I should see the following products in the basket:")
    public void iShouldSeeTheFollowingProductsInTheBasket(String basketItemsJson) throws JsonProcessingException {
        List<BasketItem> expectedItems = objectMapper.readValue(basketItemsJson,
                objectMapper.getTypeFactory().constructCollectionType(List.class, BasketItem.class));
        response.then().statusCode(200);
        List<BasketItem> actualItems = response.jsonPath().getList("items", BasketItem.class);
        for (BasketItem expectedItem : expectedItems) {
            assertThat(actualItems, hasItem(
                    allOf(
                            hasProperty("id", is(expectedItem.getId())),
                            hasProperty("quantity", is(expectedItem.getQuantity())))));
        }
    }
}
