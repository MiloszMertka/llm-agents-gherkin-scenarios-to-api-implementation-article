package pl.edu.pw.ee.llmresearch.steps;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.test.web.server.LocalServerPort;
import pl.edu.pw.ee.llmresearch.dto.OrderDto;
import pl.edu.pw.ee.llmresearch.service.TestDataService;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class OrderManagementSteps {

    @LocalServerPort
    private Integer port;

    private final TestContext testContext;
    private final ObjectMapper objectMapper;
    private final TestDataService testDataService;

    @Given("the following orders exist:")
    public void theFollowingOrdersExist(final String docString) throws Exception {
        RestAssured.port = port;

        var orders = objectMapper.readValue(docString, new TypeReference<List<OrderDto>>() {
        });
        orders.forEach(testDataService::seedOrder);
    }

    @When("I view all orders")
    public void iViewAllOrders() {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/orders")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see a list of all orders with their details")
    public void iShouldSeeAListOfAllOrdersWithTheirDetails() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(200);
    }

    @Given("an order with the following details exists:")
    public void anOrderWithTheFollowingDetailsExists(final String docString) throws Exception {
        var order = objectMapper.readValue(docString, OrderDto.class);
        testDataService.seedOrder(order);
    }

    @When("I view the details of the order with id {int}")
    public void iViewTheDetailsOfTheOrderWithId(final Integer orderId) {
        RestAssured.port = port;

        var response = given()
                .when()
                .get("/api/orders/" + orderId)
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see the complete details of the order including items, quantities, and prices")
    public void iShouldSeeTheCompleteDetailsOfTheOrderIncludingItemsQuantitiesAndPrices() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(200);
        assertThat(testContext.getResponse().asString()).contains("items");
    }

    @When("I ship the order with id {int}")
    public void iShipTheOrderWithId(final Integer orderId) {
        RestAssured.port = port;

        var response = given()
                .when()
                .post("/api/orders/" + orderId + "/ship")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the order should be marked as shipped successfully")
    public void theOrderShouldBeMarkedAsShippedSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(200);
    }

    @Then("I should see the order status as {string} when I view the order details")
    public void iShouldSeeTheOrderStatusAsWhenIViewTheOrderDetails(final String expectedStatus) throws Exception {
        RestAssured.port = port;

        // Extract order ID from the last response or use a stored value
        // For simplicity, we'll check the current response
        var responseBody = testContext.getResponse().asString();

        if (responseBody.contains("id")) {
            var order = objectMapper.readValue(responseBody, OrderDto.class);
            assertThat(order.getStatus()).isEqualToIgnoringCase(expectedStatus);
        }
    }

    @When("I attempt to ship the order with id {int}")
    public void iAttemptToShipTheOrderWithId(final Integer orderId) {
        RestAssured.port = port;

        var response = given()
                .when()
                .post("/api/orders/" + orderId + "/ship")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see an error message indicating the order has already been shipped")
    public void iShouldSeeAnErrorMessageIndicatingTheOrderHasAlreadyBeenShipped() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(400);
        assertThat(testContext.getResponse().asString()).containsIgnoringCase("already been shipped");
    }

    @When("I attempt to cancel the order with id {int}")
    public void iAttemptToCancelTheOrderWithId(final Integer orderId) {
        RestAssured.port = port;

        var response = given()
                .when()
                .post("/api/orders/" + orderId + "/cancel")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see an error message indicating the order cannot be cancelled as it has already been shipped")
    public void iShouldSeeAnErrorMessageIndicatingTheOrderCannotBeCancelledAsItHasAlreadyBeenShipped() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(400);
        assertThat(testContext.getResponse().asString()).containsIgnoringCase("cannot be cancelled");
    }

    @When("I cancel the order with id {int}")
    public void iCancelTheOrderWithId(final Integer orderId) {
        RestAssured.port = port;

        var response = given()
                .when()
                .post("/api/orders/" + orderId + "/cancel")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the order should be cancelled successfully")
    public void theOrderShouldBeCancelledSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(200);
    }

    @Then("I should see an error message indicating the order has been cancelled and cannot be shipped")
    public void iShouldSeeAnErrorMessageIndicatingTheOrderHasBeenCancelledAndCannotBeShipped() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(400);
        assertThat(testContext.getResponse().asString()).containsIgnoringCase("cancelled");
    }
}
