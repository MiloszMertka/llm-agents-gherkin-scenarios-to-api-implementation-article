package pl.edu.pw.ee.llmresearch.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.springframework.boot.test.web.server.LocalServerPort;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.model.Product;
import pl.edu.pw.ee.llmresearch.repository.InMemoryBasketRepository;
import pl.edu.pw.ee.llmresearch.repository.InMemoryOrderRepository;
import pl.edu.pw.ee.llmresearch.repository.InMemoryProductRepository;

import java.util.stream.StreamSupport;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CucumberStepDefinitions {

    private final InMemoryOrderRepository orderRepository;
    private final InMemoryProductRepository productRepository;
    private final InMemoryBasketRepository basketRepository;
    private final int port;
    private final ObjectMapper objectMapper;
    private Response lastResponse;
    private Long lastDeletedProductId;
    private Long lastRemovedBasketItemId;
    private String lastShippingDetailsJson;

    public CucumberStepDefinitions(
            @LocalServerPort int port,
            InMemoryOrderRepository orderRepository,
            InMemoryProductRepository productRepository,
            InMemoryBasketRepository basketRepository) {
        this.port = port;
        this.objectMapper = new ObjectMapper();
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.basketRepository = basketRepository;
    }

    @Before
    public void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @After
    public void tearDown() {
        orderRepository.clear();
        productRepository.clear();
        basketRepository.clear();
    }

    @When("I add a new product with the following details:")
    public void i_add_a_new_product(String json) {
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/products");
    }

    @Then("the product should be added successfully")
    public void product_added_successfully() {
        lastResponse.then()
                .statusCode(201);
    }

    @And("I should see the product in the product list")
    public void i_should_see_the_product_in_list() {
        final var id = lastResponse.jsonPath().getLong("id");
        RestAssured.given()
                .when()
                .get("/api/products/{id}", id)
                .then()
                .statusCode(200);
    }

    @Given("a product with the following details exists:")
    public void a_product_exists(String json) throws Exception {
        productRepository.save(objectMapper.readValue(json, Product.class));
    }

    @When("I update the product with the following details:")
    public void update_product(String json) throws Exception {
        final var id = objectMapper.readTree(json).get("id").asLong();
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(json)
                .put("/api/products/{id}", id);
    }

    @Then("the product should be updated successfully")
    public void product_updated() {
        lastResponse.then().statusCode(200);
    }

    @And("I should see the updated product details in the product list")
    public void see_updated_product_in_list() {
        final var updated = lastResponse.asString();
        final var id = lastResponse.jsonPath().getLong("id");
        final var fetched = RestAssured.given()
                .get("/api/products/{id}", id)
                .asString();
        assertThat(fetched, equalTo(updated));
    }

    @When("I delete the product with id {int}")
    public void delete_product_with_id(int id) {
        lastDeletedProductId = (long) id;
        lastResponse = RestAssured.given()
                .delete("/api/products/{id}", id);
    }

    @Then("the product should be deleted successfully")
    public void product_deleted_successfully() {
        lastResponse.then()
                .statusCode(204);
    }

    @And("I should not see the product in the product list")
    public void product_not_in_list() {
        RestAssured.given()
                .get("/api/products")
                .then()
                .body("id", not(hasItem(lastDeletedProductId.intValue())));
    }

    @When("I view the product details for product id {int}")
    public void view_product_details(int id) {
        lastResponse = RestAssured.given()
                .get("/api/products/{id}", id);
    }

    @Then("I should see the following product details:")
    public void i_should_see_product_details(String json) throws Exception {
        final var expected = objectMapper.readTree(json).toString();
        final var actual = objectMapper.readTree(lastResponse.asString()).toString();
        assertThat(actual, equalTo(expected));
    }

    @Given("the following products exist:")
    public void following_products_exist(String json) throws Exception {
        final var products = objectMapper.readTree(json);

        for (final var product : products) {
            productRepository.save(objectMapper.readValue(product.toString(), Product.class));
        }
    }

    @When("I list all products")
    public void list_all_products() {
        lastResponse = RestAssured.given()
                .get("/api/products");
    }

    @Then("I should see the following products in the product list:")
    public void i_should_see_the_following_products(String json) throws Exception {
        final var expected = (ArrayNode) objectMapper.readTree(json);
        final var actual = (ArrayNode) objectMapper.readTree(lastResponse.asString());

        for (final var expectedProduct : expected) {
            final var found = StreamSupport.stream(actual.spliterator(), false)
                    .anyMatch(actualProduct -> actualProduct.equals(expectedProduct));

            assertThat(found, is(true));
        }
    }

    @When("I add a product with the following details to the basket:")
    public void add_product_to_basket(String json) throws Exception {
        final var id = objectMapper.readTree(json).get("id").asLong();
        final var quantity = objectMapper.readTree(json).get("quantity").asInt();
        final var request = String.format("{\"productId\": %d, \"quantity\": %d}", id, quantity);

        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/api/basket");
    }

    @Then("the product should be added to the basket successfully")
    public void product_added_to_basket_success() {
        lastResponse.then()
                .statusCode(200);
    }

    @Given("a product with the following details is in the basket:")
    public void product_is_in_basket(String json) throws Exception {
        final var id = objectMapper.readTree(json).get("id").asLong();
        final var quantity = objectMapper.readTree(json).get("quantity").asInt();
        final var request = String.format("{\"productId\": %d, \"quantity\": %d}", id, quantity);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/api/basket");
    }

    @When("I remove the product with id {int} from the basket")
    public void remove_product_from_basket(int id) {
        lastRemovedBasketItemId = (long) id;
        lastResponse = RestAssured.given()
                .delete("/api/basket/products/{id}", id);
    }

    @Then("the product should be removed from the basket successfully")
    public void product_removed_from_basket_success() {
        lastResponse.then()
                .statusCode(204);
    }

    @And("I should not see the product in the basket")
    public void product_not_in_basket() {
        lastResponse.then().statusCode(204);
    }

    @When("I update the quantity of the product with id {int} to {int} in the basket")
    public void update_quantity_in_basket(int id, int quantity) {
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(String.format("{\"quantity\": %d}", quantity))
                .patch("/api/basket/products/{id}", id);
    }

    @Then("the product quantity should be updated successfully")
    public void product_quantity_updated() {
        lastResponse.then()
                .statusCode(200);
    }

    @When("I clear the basket")
    public void clear_the_basket() {
        lastResponse = RestAssured.given()
                .delete("/api/basket");
    }

    @When("I view the basket contents")
    public void view_basket_contents() {
        lastResponse = RestAssured.given()
                .get("/api/basket");
    }

    @Then("I should see the following products in the basket:")
    public void i_should_see_products_in_basket(String json) throws Exception {
        final var expected = (ArrayNode) objectMapper.readTree(json);
        final var actual = (ArrayNode) objectMapper.readTree(lastResponse.asString()).get("items");

        for (final var expectedProduct : expected) {
            final var found = StreamSupport.stream(actual.spliterator(), false)
                    .anyMatch(actualProduct -> {
                        var expectedId = expectedProduct.get("id").asLong();
                        var actualId = actualProduct.get("productId").asLong();
                        return expectedId == actualId;
                    });

            assertThat(found, is(true));
        }
    }

    @When("I calculate the total price of the basket")
    public void calculate_total_price() {
        lastResponse = RestAssured.given()
                .get("/api/basket/total");
    }

    @Then("the total price should be {double}")
    public void total_price_should_be(double expected) {
        lastResponse.then()
                .statusCode(200)
                .body("total", closeTo(expected, 0.01));
    }

    @Given("the basket is empty")
    public void basket_is_empty() {
        basketRepository.clear();
    }

    @Then("I should see an error message indicating the basket is empty")
    public void error_basket_empty() {
        lastResponse.then()
                .statusCode(400)
                .body("message", containsString("Basket is empty"));
    }

    @Then("I should see an error message indicating insufficient stock for the product with id {int}")
    public void error_insufficient_stock_for_product(int id) {
        lastResponse.then()
                .statusCode(400)
                .body("message", containsString("Insufficient stock for product with id " + id));
    }

    @When("I try to add {int} units of the product with id {int} to the basket")
    public void i_try_to_add_units_of_the_product_with_id_to_the_basket(int quantity, int id) {
        final var request = String.format("{\"productId\": %d, \"quantity\": %d}", id, quantity);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/api/basket");
    }

    @Then("I should see an error message indicating insufficient stock")
    public void i_should_see_an_error_message_indicating_insufficient_stock() {
        lastResponse.then()
                .statusCode(400)
                .body("message", containsString("Insufficient stock"));
    }

    @Given("the following orders exist:")
    public void following_orders_exist(String json) throws Exception {
        final var orders = objectMapper.readTree(json);

        for (final var order : orders) {
            orderRepository.save(objectMapper.readValue(order.toString(), Order.class));
        }
    }

    @When("I view all orders")
    public void view_all_orders() {
        lastResponse = RestAssured.given()
                .get("/api/orders");
    }

    @Then("I should see a list of all orders with their details")
    public void see_list_of_all_orders() {
        lastResponse.then()
                .statusCode(200)
                .body("size()", greaterThan(0))
                .body("id", everyItem(notNullValue()))
                .body("status", everyItem(notNullValue()))
                .body("customer", everyItem(notNullValue()));
    }

    @Given("an order with the following details exists:")
    public void an_order_with_details_exists(String json) throws Exception {
        orderRepository.save(objectMapper.readValue(json, Order.class));
    }

    @When("I view the details for order id {int}")
    public void view_order_details(int id) {
        lastResponse = RestAssured.given()
                .get("/api/orders/{id}", id);
    }

    @Then("I should see the complete details of the order including items, quantities, and prices")
    public void i_should_see_the_complete_details_of_the_order_including_items_quantities_and_prices() {
        lastResponse.then()
                .statusCode(200)
                .body("items", not(empty()))
                .body("items[0].productId", notNullValue())
                .body("items[0].quantity", notNullValue())
                .body("items[0].price", notNullValue());
    }

    @When("I ship the order with id {int}")
    public void ship_order(int id) {
        lastResponse = RestAssured.given()
                .post("/api/orders/{id}/ship", id);
    }

    @Then("the order should be marked as shipped successfully")
    public void order_marked_shipped() {
        lastResponse.then()
                .statusCode(200);
    }

    @And("I should see the order status as \"Shipped\" when I view the order details")
    public void see_order_status_shipped() {
        final var id = lastResponse.jsonPath().getLong("id");
        RestAssured.given()
                .get("/api/orders/{id}", id)
                .then()
                .body("status", equalTo("SHIPPED"));
    }

    @When("I attempt to ship the order with id {int}")
    public void attempt_ship_order(int id) {
        lastResponse = RestAssured.given()
                .post("/api/orders/{id}/ship", id);
    }

    @Then("I should see an error message indicating the order has already been shipped")
    public void error_already_shipped() {
        lastResponse.then()
                .statusCode(400)
                .body("message", containsString("already shipped"));
    }

    @When("I attempt to cancel the order with id {int}")
    public void attempt_cancel_order(int id) {
        lastResponse = RestAssured.given()
                .post("/api/orders/{id}/cancel", id);
    }

    @Then("I should see an error message indicating the order cannot be cancelled as it has already been shipped")
    public void error_cannot_cancel_shipped() {
        lastResponse.then()
                .statusCode(400)
                .body("message", containsString("cannot be cancelled"));
    }

    @When("I cancel the order with id {int}")
    public void cancel_order(int id) {
        lastResponse = RestAssured.given()
                .post("/api/orders/{id}/cancel", id);
    }

    @Then("the order should be cancelled successfully")
    public void order_cancelled_successfully() {
        lastResponse.then()
                .statusCode(200);
    }

    @And("I should see the order status as \"Cancelled\" when I view the order details")
    public void see_order_status_cancelled() {
        final var id = lastResponse.jsonPath().getLong("id");
        RestAssured.given()
                .get("/api/orders/{id}", id)
                .then()
                .body("status", equalTo("CANCELLED"));
    }

    @Then("I should see an error message indicating the order has been cancelled and cannot be shipped")
    public void error_order_cancelled_cannot_ship() {
        lastResponse.then()
                .statusCode(400)
                .body("message", containsString("has been cancelled"));
    }

    @And("I have provided the following shipping details:")
    public void provided_shipping_details(String json) {
        lastShippingDetailsJson = json;
    }

    @When("I proceed to checkout with the following payment details:")
    public void proceed_checkout_with_payment(String json) {
        final var request = String.format("{\"shippingDetails\": %s, \"paymentDetails\": %s}", lastShippingDetailsJson,
                json);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/api/checkout");
    }

    @Then("the checkout should be completed successfully")
    public void checkout_completed_successfully() {
        lastResponse.then()
                .statusCode(200)
                .body("status", equalTo("PROCESSING"));
    }

    @And("I should receive an order confirmation")
    public void receive_order_confirmation() {
        lastResponse.then()
                .body("id", notNullValue());
    }

    @Then("I should see an error message indicating invalid payment details")
    public void error_invalid_payment_details() {
        lastResponse.then()
                .statusCode(400)
                .body("message", containsString("Invalid payment details"));
    }

    @And("the product with id {int} has only {int} units in stock")
    public void product_has_only_units_in_stock(int id, int stock) throws Exception {
        final var productJson = String.format("{\"id\": %d,\"name\": \"Laptop Stand\",\"price\": 39.99,\"stock\": %d}",
                id, stock);
        productRepository.save(objectMapper.readValue(productJson, Product.class));
    }

    @When("I attempt to proceed to checkout")
    public void attempt_checkout_empty() {
        final var shipping = "{\"name\": \"Alice Johnson\",\"address\": \"789 Pine St, Sometown, USA\",\"phone\": \"555-9012\"}";
        final var payment = "{\"cardNumber\": \"4111111111111111\",\"expiryDate\": \"12/25\",\"cvv\": \"123\"}";
        final var request = String.format("{\"shippingDetails\": %s, \"paymentDetails\": %s}", shipping, payment);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/api/checkout");
    }

    @When("I view the details of the order with id {int}")
    public void i_view_the_details_of_the_order_with_id(Integer id) {
        lastResponse = RestAssured.given()
                .get("/api/orders/{id}", id);
    }
}
