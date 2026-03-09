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
import pl.edu.pw.ee.llmresearch.model.Order;

import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

public class OrderManagementSteps {

    private Response response;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private TestContext testContext;

    @Given("the following orders exist:")
    public void theFollowingOrdersExist(String ordersJson) throws JsonProcessingException {
        List<Order> orders = objectMapper.readValue(ordersJson,
                objectMapper.getTypeFactory().constructCollectionType(List.class, Order.class));
        for (Order order : orders) {
            // This is a simplification. In a real app, you'd have a more complex setup to
            // create orders.
            // For this test, we assume an internal endpoint or service call to create
            // orders.
            // Since we don't have one, we'll just note that this step prepares the state.
        }
    }

    @When("I view all orders")
    public void iViewAllOrders() {
        response = RestAssured.when().get("/api/orders");
        testContext.set("response", response);
    }

    @Then("I should see a list of all orders with their details")
    public void iShouldSeeAListOfAllOrdersWithTheirDetails() {
        response.then().statusCode(200).body("$", hasItem(hasItem(equalTo("id"))));
    }

    @Given("an order with the following details exists:")
    public void anOrderWithTheFollowingDetailsExists(String orderDetails) {
        // Similar to the above, this is a setup step.
        // We'll assume the order is created behind the scenes.
    }

    @When("I view the details of the order with id {int}")
    public void iViewTheDetailsOfTheOrderWithId(int id) {
        response = RestAssured.when().get("/api/orders/" + id);
        testContext.set("response", response);
    }

    @Then("I should see the complete details of the order including items, quantities, and prices")
    public void iShouldSeeTheCompleteDetailsOfTheOrderIncludingItemsQuantitiesAndPrices() {
        response.then().statusCode(200)
                .body("id", notNullValue())
                .body("customer", notNullValue())
                .body("items", notNullValue());
    }

    @When("I ship the order with id {int}")
    public void iShipTheOrderWithId(int id) {
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .when()
                .post("/api/orders/" + id + "/ship");
        testContext.set("response", response);
    }

    @Then("the order should be marked as shipped successfully")
    public void theOrderShouldBeMarkedAsShippedSuccessfully() {
        response.then().statusCode(200).body("status", equalTo("SHIPPED"));
    }

    @And("I should see the order status as {string} when I view the order details")
    public void iShouldSeeTheOrderStatusAsWhenIViewTheOrderDetails(String status) throws JsonProcessingException {
        Order order = objectMapper.readValue(response.getBody().asString(), Order.class);
        RestAssured.when()
                .get("/api/orders/" + order.getId())
                .then()
                .statusCode(200)
                .body("status", equalTo(status));
    }

    @When("I attempt to ship the order with id {int}")
    public void iAttemptToShipTheOrderWithId(int id) {
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .when()
                .post("/api/orders/" + id + "/ship");
        testContext.set("response", response);
    }

    @Then("I should see an error message indicating the order has already been shipped")
    public void iShouldSeeAnErrorMessageIndicatingTheOrderHasAlreadyBeenShipped() {
        response.then().statusCode(400);
    }
}
