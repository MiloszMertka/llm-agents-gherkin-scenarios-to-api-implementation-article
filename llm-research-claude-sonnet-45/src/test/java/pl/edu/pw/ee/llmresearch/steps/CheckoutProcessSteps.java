package pl.edu.pw.ee.llmresearch.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import lombok.RequiredArgsConstructor;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;
import org.springframework.boot.test.web.server.LocalServerPort;
import pl.edu.pw.ee.llmresearch.dto.CheckoutRequestDto;
import pl.edu.pw.ee.llmresearch.dto.CustomerDto;
import pl.edu.pw.ee.llmresearch.dto.PaymentDetailsDto;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class CheckoutProcessSteps {

    @LocalServerPort
    private Integer port;

    private final TestContext testContext;
    private final ObjectMapper objectMapper;

    private CustomerDto shippingDetails;

    @Given("the basket is empty")
    public void theBasketIsEmpty() {
        RestAssured.port = port;

        given()
                .when()
                .delete("/api/basket");
    }

    @Given("I have provided the following shipping details:")
    public void iHaveProvidedTheFollowingShippingDetails(final String docString) throws Exception {
        shippingDetails = objectMapper.readValue(docString, CustomerDto.class);
    }

    @When("I proceed to checkout with the following payment details:")
    public void iProceedToCheckoutWithTheFollowingPaymentDetails(final String docString) throws Exception {
        RestAssured.port = port;

        var paymentDetails = objectMapper.readValue(docString, PaymentDetailsDto.class);

        var checkoutRequest = CheckoutRequestDto.builder()
                .shippingDetails(shippingDetails)
                .paymentDetails(paymentDetails)
                .build();

        var response = given()
                .contentType(ContentType.JSON)
                .body(checkoutRequest)
                .when()
                .post("/api/checkout")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("the checkout should be completed successfully")
    public void theCheckoutShouldBeCompletedSuccessfully() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(201);
    }

    @Then("I should receive an order confirmation")
    public void iShouldReceiveAnOrderConfirmation() {
        assertThat(testContext.getResponse().asString()).contains("orderId");
    }

    @When("I attempt to proceed to checkout")
    public void iAttemptToProceedToCheckout() {
        RestAssured.port = port;

        var checkoutRequest = CheckoutRequestDto.builder()
                .shippingDetails(CustomerDto.builder()
                        .name("Test User")
                        .address("Test Address")
                        .phone("123456789")
                        .build())
                .paymentDetails(PaymentDetailsDto.builder()
                        .cardNumber("4111111111111111")
                        .expiryDate("12/25")
                        .cvv("123")
                        .build())
                .build();

        var response = given()
                .contentType(ContentType.JSON)
                .body(checkoutRequest)
                .when()
                .post("/api/checkout")
                .then()
                .extract()
                .response();

        testContext.setResponse(response);
    }

    @Then("I should see an error message indicating the basket is empty")
    public void iShouldSeeAnErrorMessageIndicatingTheBasketIsEmpty() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(400);
        assertThat(testContext.getResponse().asString()).containsIgnoringCase("empty basket");
    }

    @Then("I should see an error message indicating invalid payment details")
    public void iShouldSeeAnErrorMessageIndicatingInvalidPaymentDetails() {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(400);
        assertThat(testContext.getResponse().asString()).containsIgnoringCase("Invalid payment");
    }

    @Given("the product with id {int} has only {int} units in stock")
    public void theProductWithIdHasOnlyUnitsInStock(final Integer productId, final Integer stock) {
        RestAssured.port = port;

        // Update the product to have limited stock
        var productDto = pl.edu.pw.ee.llmresearch.dto.ProductDto.builder()
                .id(productId.longValue())
                .stock(stock)
                .build();

        given()
                .contentType(ContentType.JSON)
                .body(productDto)
                .when()
                .put("/api/products/" + productId);
    }

    @Then("I should see an error message indicating insufficient stock for the product with id {int}")
    public void iShouldSeeAnErrorMessageIndicatingInsufficientStockForTheProductWithId(final Integer productId) {
        assertThat(testContext.getResponse().statusCode()).isEqualTo(400);
        assertThat(testContext.getResponse().asString()).containsIgnoringCase("Insufficient stock");
    }
}
