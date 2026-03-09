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
//public class CheckoutProcessSteps {
//
//    @Autowired
//    private Environment environment;
//
//    private Response response;
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Given("the basket contains the following products:")
//    public void theBasketContainsTheFollowingProducts(String json) throws Exception {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        var products = objectMapper.readTree(json);
//        for (var product : products) {
//            var productId = product.get("id").asLong();
//            var quantity = product.get("quantity").asInt();
//            RestAssured.given()
//                    .contentType("application/json")
//                    .body("{\"productId\":" + productId + ",\"quantity\":" + quantity + "}")
//                    .post("/basket");
//        }
//    }
//
//    @Given("I have provided the following shipping details:")
//    public void iHaveProvidedTheFollowingShippingDetails(String json) {
//        // Store for later
//        this.shippingDetails = json;
//    }
//
//    private String shippingDetails;
//
//    @When("I proceed to checkout with the following payment details:")
//    public void iProceedToCheckoutWithTheFollowingPaymentDetails(String paymentJson) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        var checkoutRequest = "{\"shippingDetails\":" + shippingDetails + ",\"paymentDetails\":" + paymentJson + "}";
//        response = RestAssured.given()
//                .contentType("application/json")
//                .body(checkoutRequest)
//                .post("/checkout");
//    }
//
//    @Then("the checkout should be completed successfully")
//    public void theCheckoutShouldBeCompletedSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Then("I should receive an order confirmation")
//    public void iShouldReceiveAnOrderConfirmation() {
//        // Assume the response is the order
//    }
//
//    @Given("the basket is empty")
//    public void theBasketIsEmpty() {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        RestAssured.delete("/basket");
//    }
//
//    @When("I attempt to proceed to checkout")
//    public void iAttemptToProceedToCheckout() {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        var checkoutRequest = "{\"shippingDetails\":" + shippingDetails
//                + ",\"paymentDetails\":{\"cardNumber\":\"4111111111111111\",\"expiryDate\":\"12/25\",\"cvv\":\"123\"}}";
//        response = RestAssured.given()
//                .contentType("application/json")
//                .body(checkoutRequest)
//                .post("/checkout");
//    }
//
//    @Then("I should see an error message indicating the basket is empty")
//    public void iShouldSeeAnErrorMessageIndicatingTheBasketIsEmpty() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//    }
//
//    @Then("I should see an error message indicating invalid payment details")
//    public void iShouldSeeAnErrorMessageIndicatingInvalidPaymentDetails() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//    }
//
//    @Given("the product with id {long} has only {int} units in stock")
//    public void theProductWithIdHasOnlyUnitsInStock(Long id, int stock) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        // Update product stock
//        var updateJson = "{\"stock\":" + stock + "}";
//        RestAssured.given()
//                .contentType("application/json")
//                .body(updateJson)
//                .put("/products/" + id);
//    }
//
//    @Then("I should see an error message indicating insufficient stock")
//    public void iShouldSeeAnErrorMessageIndicatingInsufficientStock() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//    }
//}