package pl.edu.pw.ee.llmresearch.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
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
import org.springframework.util.ReflectionUtils;
import pl.edu.pw.ee.llmresearch.model.Basket;
import pl.edu.pw.ee.llmresearch.model.Order;
import pl.edu.pw.ee.llmresearch.model.Product;
import pl.edu.pw.ee.llmresearch.repository.BasketRepository;
import pl.edu.pw.ee.llmresearch.repository.OrderRepository;
import pl.edu.pw.ee.llmresearch.repository.ProductRepository;

import java.util.Locale;
import java.util.stream.StreamSupport;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CucumberStepDefinitions {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final BasketRepository basketRepository;
    private final int port;
    private final ObjectMapper objectMapper;
    private Response lastResponse;
    private Long lastDeletedProductId;
    private Long lastRemovedBasketItemId;
    private String lastShippingDetailsJson;

    public CucumberStepDefinitions(
            @LocalServerPort int port,
            OrderRepository orderRepository,
            ProductRepository productRepository,
            BasketRepository basketRepository
    ) {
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
        ReflectionUtils.makeAccessible(ReflectionUtils.findField(ProductRepository.class, "products"));
        final var productsField = ReflectionUtils.getField(
                ReflectionUtils.findField(ProductRepository.class, "products"),
                productRepository
        );
        ((java.util.Map<?, ?>) productsField).clear();
        ReflectionUtils.makeAccessible(ReflectionUtils.findField(OrderRepository.class, "orders"));
        final var ordersField = ReflectionUtils.getField(
                ReflectionUtils.findField(OrderRepository.class, "orders"),
                orderRepository
        );
        ((java.util.Map<?, ?>) ordersField).clear();
        basketRepository.clearBasket();
    }

    @When("I add a new product with the following details:")
    public void i_add_a_new_product(String json) {
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/products");
    }

    @Then("the product should be added successfully")
    public void product_added_successfully() {
        lastResponse.then()
                .statusCode(200);
    }

    @And("I should see the product in the product list")
    public void i_should_see_the_product_in_list() {
        final var id = lastResponse.jsonPath().getLong("id");
        RestAssured.given()
                .when()
                .get("/products/{id}", id)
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
                .put("/products/{id}", id);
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
                .get("/products/{id}", id)
                .asString();
        assertThat(fetched, equalTo(updated));
    }

    @When("I delete the product with id {int}")
    public void delete_product_with_id(int id) {
        lastDeletedProductId = (long) id;
        lastResponse = RestAssured.given()
                .delete("/products/{id}", id);
    }

    @Then("the product should be deleted successfully")
    public void product_deleted_successfully() {
        lastResponse.then()
                .statusCode(204);
    }

    @And("I should not see the product in the product list")
    public void product_not_in_list() {
        RestAssured.given()
                .get("/products")
                .then()
                .body("id", not(hasItem(lastDeletedProductId.intValue())));
    }

    @When("I view the product details for product id {int}")
    public void view_product_details(int id) {
        lastResponse = RestAssured.given()
                .get("/products/{id}", id);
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
                .get("/products");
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
        final var productId = objectMapper.readTree(json).get("id").asLong();
        final var productJson = String.format("{\"id\": %d,\"name\": \"Laptop Stand\",\"price\": 39.99,\"stock\": 100}", productId);
        productRepository.save(objectMapper.readValue(productJson, Product.class));
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(json.replace("\"id\"", "\"productId\""))
                .post("/basket");
    }

    @Then("the product should be added to the basket successfully")
    public void product_added_to_basket_success() {
        lastResponse.then()
                .statusCode(200);
    }

    @And("I should see the product in the basket")
    public void see_product_in_basket() {
        RestAssured.given()
                .get("/basket")
                .prettyPeek()
                .then()
                .body("items[0].product.id", notNullValue());
    }

    @Given("a product with the following details is in the basket:")
    public void product_is_in_basket(String json) throws Exception {
        final var productId = objectMapper.readTree(json).get("id").asLong();
        final var productJson = String.format("{\"id\": %d,\"name\": \"Laptop Stand\",\"price\": 39.99,\"stock\": 100}", productId);
        productRepository.save(objectMapper.readValue(productJson, Product.class));
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(json.replace("\"id\"", "\"productId\""))
                .post("/basket");
    }

    @When("I remove the product with id {int} from the basket")
    public void remove_product_from_basket(int id) {
        lastRemovedBasketItemId = (long) id;
        lastResponse = RestAssured.given()
                .delete("/basket/{id}", id);
    }

    @Then("the product should be removed from the basket successfully")
    public void product_removed_from_basket_success() {
        lastResponse.then()
                .statusCode(204);
    }

    @And("I should not see the product in the basket")
    public void product_not_in_basket() {
        RestAssured.given()
                .get("/basket")
                .then()
                .body("id", not(hasItem(lastRemovedBasketItemId)));
    }

    @When("I update the quantity of the product with id {int} to {int} in the basket")
    public void update_quantity_in_basket(int id, int quantity) {
        lastResponse = RestAssured.given()
                .put("/basket/{id}/quantity/{quantity}", id, quantity);
    }

    @Then("the product quantity should be updated successfully")
    public void product_quantity_updated() {
        lastResponse.then()
                .statusCode(200);
    }

    @Given("the basket contains the following products:")
    public void basket_contains_products(String json) throws Exception {
        final var items = objectMapper.readTree(json);

        for (final var item : items) {
            final var id = item.get("id").asLong();
            final var name = item.get("name").asText();
            final var price = item.get("price").asDouble();
            final var productJson = String.format(Locale.US, "{\"id\": %d,\"name\": \"%s\",\"price\": %.2f,\"stock\": 100}", id, name, price);
            productRepository.save(objectMapper.readValue(productJson, Product.class));
        }
        
        final var wrappedJson = String.format("{\"items\": %s}", json);
        final var basket = objectMapper.readValue(wrappedJson, Basket.class);
        basketRepository.saveBasket(basket);
    }

    @When("I clear the basket")
    public void clear_the_basket() {
        lastResponse = RestAssured.given()
                .delete("/basket");
    }

    @Then("the basket should be empty")
    public void basket_should_be_empty() {
        RestAssured.given()
                .get("/basket")
                .then()
                .body("size()", is(0));
    }

    @When("I view the basket contents")
    public void view_basket_contents() {
        lastResponse = RestAssured.given()
                .get("/basket");
    }

    @Then("I should see the following products in the basket:")
    public void i_should_see_products_in_basket(String json) throws Exception {
        final var expected = objectMapper.readTree(json).toString();
        final var actual = objectMapper.readTree(lastResponse.asString()).toString();
        assertThat(actual, equalTo(expected));
    }

    @When("I calculate the total price of the basket")
    public void calculate_total_price() {
        lastResponse = RestAssured.given()
                .get("/basket/total");
    }

    @Then("the total price should be {double}")
    public void total_price_should_be(double expected) {
        lastResponse.then()
                .statusCode(200)
                .body("total", closeTo(expected, 0.01));
    }

    @Given("the basket is empty")
    public void basket_is_empty() {
        basketRepository.clearBasket();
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
        final var item = String.format("{\"id\": %d,\"name\": \"Laptop Stand\",\"price\": 39.99,\"quantity\": %d}", id, quantity);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(item)
                .post("/basket");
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
            final var status = order.get("status").asText().toUpperCase();
            ((ObjectNode) order).put("status", status);
            orderRepository.save(objectMapper.readValue(order.toString(), Order.class));
        }
    }

    @When("I view all orders")
    public void view_all_orders() {
        lastResponse = RestAssured.given()
                .get("/orders");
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
        final var order = objectMapper.readTree(json);
        final var status = order.get("status").asText().toUpperCase();
        ((ObjectNode) order).put("status", status);
        orderRepository.save(objectMapper.readValue(order.toString(), Order.class));
    }

    @When("I view the details of the order with id {int}")
    public void view_order_details(int id) {
        lastResponse = RestAssured.given()
                .get("/orders/{id}", id);
    }

    @Then("I should see the complete details of the order including items, quantities, and prices")
    public void see_complete_order_details() {
        lastResponse.then()
                .statusCode(200)
                .body("items.size()", greaterThan(0))
                .body("customer.name", notNullValue())
                .body("customer.address", notNullValue())
                .body("customer.phone", notNullValue())
                .body("status", notNullValue())
                .body("items[0].id", notNullValue())
                .body("items[0].name", notNullValue())
                .body("items[0].quantity", notNullValue())
                .body("items[0].price", notNullValue());
    }

    @When("I ship the order with id {int}")
    public void ship_order(int id) {
        lastResponse = RestAssured.given()
                .post("/orders/{id}/ship", id);
    }

    @Then("the order should be marked as shipped successfully")
    public void order_marked_shipped() {
        lastResponse.then()
                .statusCode(200)
                .body("status", equalTo("Shipped"));
    }

    @And("I should see the order status as \"Shipped\" when I view the order details")
    public void see_order_status_shipped() {
        final var id = lastResponse.jsonPath().getLong("id");
        RestAssured.given()
                .get("/orders/{id}", id)
                .then()
                .body("status", equalTo("Shipped"));
    }

    @When("I attempt to ship the order with id {int}")
    public void attempt_ship_order(int id) {
        lastResponse = RestAssured.given()
                .post("/orders/{id}/ship", id);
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
                .post("/orders/{id}/cancel", id);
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
                .post("/orders/{id}/cancel", id);
    }

    @Then("the order should be cancelled successfully")
    public void order_cancelled_successfully() {
        lastResponse.then()
                .statusCode(200)
                .body("status", equalTo("Cancelled"));
    }

    @And("I should see the order status as \"Cancelled\" when I view the order details")
    public void see_order_status_cancelled() {
        final var id = lastResponse.jsonPath().getLong("id");
        RestAssured.given()
                .get("/orders/{id}", id)
                .then()
                .body("status", equalTo("Cancelled"));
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
        final var request = String.format("{\"shipping\": %s, \"payment\": %s}", lastShippingDetailsJson, json);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/checkout");
    }

    @Then("the checkout should be completed successfully")
    public void checkout_completed_successfully() {
        lastResponse.then()
                .statusCode(201)
                .body("status", equalTo("Processing"));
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
        final var productJson = String.format("{\"id\": %d,\"name\": \"Laptop Stand\",\"price\": 39.99,\"stock\": %d}", id, stock);
        productRepository.save(objectMapper.readValue(productJson, Product.class));
    }

    @When("I attempt to proceed to checkout")
    public void attempt_checkout_empty() {
        final var shipping = "{\"name\": \"Alice Johnson\",\"address\": \"789 Pine St, Sometown, USA\",\"phone\": \"555-9012\"}";
        final var payment = "{\"cardNumber\": \"4111111111111111\",\"expiryDate\": \"12/25\",\"cvv\": \"123\"}";
        final var request = String.format("{\"shipping\": %s, \"payment\": %s}", shipping, payment);
        lastResponse = RestAssured.given()
                .contentType(ContentType.JSON)
                .body(request)
                .post("/checkout");
    }

}
