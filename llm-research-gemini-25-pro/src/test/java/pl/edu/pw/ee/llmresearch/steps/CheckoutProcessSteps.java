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

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class CheckoutProcessSteps {

    private Response response;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private TestContext testContext;

    @And("I have provided the following shipping details:")
    public void iHaveProvidedTheFollowingShippingDetails(String shippingDetails) {
        testContext.set("shippingDetails", shippingDetails);
    }

    @When("I proceed to checkout with the following payment details:")
    public void iProceedToCheckoutWithTheFollowingPaymentDetails(String paymentDetails) throws JsonProcessingException {
        String shippingDetails = testContext.get("shippingDetails", String.class);
        String checkoutRequest = String.format("{\"customer\": %s, \"paymentDetails\": %s}", shippingDetails,
                paymentDetails);

        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(checkoutRequest)
                .when()
                .post("/api/checkout");
        testContext.set("response", response);
    }

    @Then("the checkout should be completed successfully")
    public void theCheckoutShouldBeCompletedSuccessfully() {
        response.then().statusCode(200);
    }

    @And("I should receive an order confirmation")
    public void iShouldReceiveAnOrderConfirmation() {
        response.then().body("orderId", notNullValue())
                .body("status", equalTo("PROCESSING"))
                .body("message", equalTo("Order placed successfully"));
    }

    @Given("the basket is empty")
    public void theBasketIsEmpty() {
        RestAssured.when().delete("/api/basket").then().statusCode(204);
    }

    @When("I attempt to proceed to checkout")
    public void iAttemptToProceedToCheckout() {
        String checkoutRequest = "{\"customer\": {\"name\": \"test\", \"address\": \"test\", \"phone\": \"test\"}, \"paymentDetails\": {\"cardNumber\": \"4111111111111111\", \"expiryDate\": \"12/25\", \"cvv\": \"123\"}}";
        response = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(checkoutRequest)
                .when()
                .post("/api/checkout");
        testContext.set("response", response);
    }

    @Then("I should see an error message indicating the basket is empty")
    public void iShouldSeeAnErrorMessageIndicatingTheBasketIsEmpty() {
        response.then().statusCode(400).body("message", equalTo("Basket is empty"));
    }

    @Then("I should see an error message indicating invalid payment details")
    public void iShouldSeeAnErrorMessageIndicatingInvalidPaymentDetails() {
        response.then().statusCode(400).body("message", equalTo("Invalid payment details"));
    }

    @And("the product with id {int} has only {int} units in stock")
    public void theProductWithIdHasOnlyUnitsInStock(int id, int stock) throws JsonProcessingException {
        Response productResponse = RestAssured.when().get("/api/products/" + id);
        Product product = objectMapper.readValue(productResponse.getBody().asString(), Product.class);
        product.setStock(stock);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(objectMapper.writeValueAsString(product))
                .when()
                .put("/api/products/" + id)
                .then()
                .statusCode(200);
    }
}
