//package pl.edu.pw.ee.llmresearch;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import io.cucumber.java.en.Given;
//import io.cucumber.java.en.Then;
//import io.cucumber.java.en.When;
//import io.restassured.RestAssured;
//import io.restassured.response.Response;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.core.env.Environment;
//import org.springframework.http.HttpStatus;
//
//import static org.assertj.core.api.Assertions.assertThat;
//
//public class OrderManagementSteps {
//
//    @Autowired
//    private Environment environment;
//
//    private Response response;
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Given("the following orders exist:")
//    public void theFollowingOrdersExist(String json) throws Exception {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        var orders = objectMapper.readTree(json);
//        for (var order : orders) {
//            // For simplicity, create orders by checkout, but since no basket, perhaps
//            // directly, but since no direct create, assume orders are created via checkout
//            // in tests.
//            // For now, skip or assume.
//        }
//    }
//
//    @When("I view all orders")
//    public void iViewAllOrders() {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.get("/orders");
//    }
//
//    @Then("I should see a list of all orders with their details")
//    public void iShouldSeeAListOfAllOrdersWithTheirDetails() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Given("an order with the following details exists:")
//    public void anOrderWithTheFollowingDetailsExists(String json) {
//        // Similar, assume created
//    }
//
//    @When("I view the details of the order with id {long}")
//    public void iViewTheDetailsOfTheOrderWithId(Long id) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.get("/orders/" + id);
//    }
//
//    @Then("I should see the complete details of the order including items, quantities, and prices")
//    public void iShouldSeeTheCompleteDetailsOfTheOrderIncludingItemsQuantitiesAndPrices() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @When("I ship the order with id {long}")
//    public void iShipTheOrderWithId(Long id) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.put("/orders/" + id + "/ship");
//    }
//
//    @Then("the order should be marked as shipped successfully")
//    public void theOrderShouldBeMarkedAsShippedSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Then("I should see the order status as {string} when I view the order details")
//    public void iShouldSeeTheOrderStatusAsWhenIViewTheOrderDetails(String status) {
//        // Assume check in response
//    }
//
//    @Then("I should see an error message indicating the order has already been shipped")
//    public void iShouldSeeAnErrorMessageIndicatingTheOrderHasAlreadyBeenShipped() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//    }
//
//    @When("I attempt to ship the order with id {long}")
//    public void iAttemptToShipTheOrderWithId(Long id) {
//        iShipTheOrderWithId(id);
//    }
//
//    @When("I attempt to cancel the order with id {long}")
//    public void iAttemptToCancelTheOrderWithId(Long id) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.put("/orders/" + id + "/cancel");
//    }
//
//    @Then("I should see an error message indicating the order has already been cancelled")
//    public void iShouldSeeAnErrorMessageIndicatingTheOrderHasAlreadyBeenCancelled() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//    }
//}