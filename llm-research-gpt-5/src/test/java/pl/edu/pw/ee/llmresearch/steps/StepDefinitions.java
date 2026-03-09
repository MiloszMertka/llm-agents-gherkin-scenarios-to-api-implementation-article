//package pl.edu.pw.ee.llmresearch.steps;
//
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import io.cucumber.java.Before;
//import io.cucumber.java.en.And;
//import io.cucumber.java.en.Given;
//import io.cucumber.java.en.Then;
//import io.cucumber.java.en.When;
//import io.restassured.RestAssured;
//import io.restassured.response.Response;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import pl.edu.pw.ee.llmresearch.domain.*;
//import pl.edu.pw.ee.llmresearch.service.OrderService;
//
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.util.List;
//
//import static io.restassured.RestAssured.given;
//import static org.hamcrest.MatcherAssert.assertThat;
//import static org.hamcrest.Matchers.*;
//
//public class StepDefinitions {
//
//    @LocalServerPort
//    private int port;
//
//    @Autowired
//    private ObjectMapper objectMapper;
//
//    private Response lastResponse;
//    private Long lastDeletedProductId;
//    private Long lastRemovedBasketItemId;
//    private ShippingDetails lastShippingDetails;
//
//    @Autowired
//    private OrderService orderService;
//
//    @Before
//    public void setup() {
//        RestAssured.baseURI = "http://localhost";
//        RestAssured.port = port;
//        // wyczyść stan
//        given().delete("/products").then().statusCode(anyOf(is(204), is(200), is(404)));
//        given().delete("/basket").then().statusCode(anyOf(is(204), is(200), is(404)));
//    }
//
//    // Utility methods
//    private <T> T readJson(String json, Class<T> clazz) throws IOException {
//        return objectMapper.readValue(json, clazz);
//    }
//
//    private <T> T readJsonRef(String json, TypeReference<T> type) throws IOException {
//        return objectMapper.readValue(json, type);
//    }
//
//    // Product Management Steps
//    @When("I add a new product with the following details:")
//    public void i_add_a_new_product(String docString) throws Exception {
//        lastResponse = given()
//                .contentType("application/json")
//                .body(docString)
//                .when().post("/products");
//    }
//
//    @Then("the product should be added successfully")
//    public void product_added_successfully() {
//        lastResponse.then().statusCode(201);
//    }
//
//    @And("I should see the product in the product list")
//    public void i_should_see_the_product_in_list() {
//        var created = lastResponse.jsonPath().getLong("id");
//        given().when().get("/products/{id}", created).then().statusCode(200);
//    }
//
//    @Given("a product with the following details exists:")
//    public void a_product_exists(String docString) {
//        // create (id zostanie zachowany jeśli obecny w payload)
//        lastResponse = given().contentType("application/json").body(docString).post("/products");
//    }
//
//    @When("I update the product with the following details:")
//    public void update_product(String docString) throws Exception {
//        var p = readJson(docString, Product.class);
//        lastResponse = given().contentType("application/json").body(p).put("/products/{id}", p.id());
//    }
//
//    @Then("the product should be updated successfully")
//    public void product_updated() {
//        lastResponse.then().statusCode(200);
//    }
//
//    @And("I should see the updated product details in the product list")
//    public void see_updated_product_in_list() throws Exception {
//        var updated = lastResponse.as(Product.class);
//        var fetched = given().get("/products/{id}", updated.id()).as(Product.class);
//        assertThat(fetched, equalTo(updated));
//    }
//
//    @When("I delete the product with id {int}")
//    public void delete_product_with_id(Integer id) {
//        lastDeletedProductId = id.longValue();
//        lastResponse = given().delete("/products/{id}", id);
//    }
//
//    @Then("the product should be deleted successfully")
//    public void product_deleted_successfully() {
//        lastResponse.then().statusCode(204);
//    }
//
//    @And("I should not see the product in the product list")
//    public void product_not_in_list() {
//        given().get("/products").then().body("id", not(hasItem(lastDeletedProductId.intValue())));
//    }
//
//    @When("I view the product details for product id {int}")
//    public void view_product_details(Integer id) {
//        lastResponse = given().get("/products/{id}", id);
//    }
//
//    @Then("I should see the following product details:")
//    public void i_should_see_product_details(String docString) throws Exception {
//        var expected = readJson(docString, Product.class);
//        var actual = lastResponse.as(Product.class);
//        assertThat(actual, equalTo(expected));
//    }
//
//    @Given("the following products exist:")
//    public void following_products_exist(String docString) throws Exception {
//        var products = readJsonRef(docString, new TypeReference<List<Product>>() {
//        });
//        products.forEach(p -> given().contentType("application/json").body(p).post("/products").then()
//                .statusCode(anyOf(is(201), is(200))));
//    }
//
//    @When("I list all products")
//    public void list_all_products() {
//        lastResponse = given().get("/products");
//    }
//
//    @Then("I should see the following products in the product list:")
//    public void i_should_see_the_following_products(String docString) throws Exception {
//        var expected = readJsonRef(docString, new TypeReference<List<Product>>() {
//        });
//        var actual = lastResponse.jsonPath().getList("", Product.class);
//        assertThat(actual, equalTo(expected));
//    }
//
//    // Basket Management
//    @When("I add a product with the following details to the basket:")
//    public void add_product_to_basket(String docString) {
//        lastResponse = given().contentType("application/json").body(docString).post("/basket");
//    }
//
//    @Then("the product should be added to the basket successfully")
//    public void product_added_to_basket_success() {
//        lastResponse.then().statusCode(201);
//    }
//
//    @And("I should see the product in the basket")
//    public void see_product_in_basket() {
//        Long id = lastResponse.jsonPath().getLong("id");
//        given().get("/basket").then().body("id", hasItem(id.intValue()));
//    }
//
//    @Given("a product with the following details is in the basket:")
//    public void product_is_in_basket(String docString) {
//        lastResponse = given().contentType("application/json").body(docString).post("/basket");
//    }
//
//    @When("I remove the product with id {int} from the basket")
//    public void remove_product_from_basket(Integer id) {
//        lastRemovedBasketItemId = id.longValue();
//        lastResponse = given().delete("/basket/{id}", id);
//    }
//
//    @Then("the product should be removed from the basket successfully")
//    public void product_removed_from_basket_success() {
//        lastResponse.then().statusCode(204);
//    }
//
//    @And("I should not see the product in the basket")
//    public void product_not_in_basket() {
//        given().get("/basket").then().body("id", not(hasItem(lastRemovedBasketItemId.intValue())));
//    }
//
//    @When("I update the quantity of the product with id {int} to {int} in the basket")
//    public void update_quantity_in_basket(Integer id, Integer qty) {
//        lastResponse = given().put("/basket/{id}/quantity/{quantity}", id, qty);
//    }
//
//    @Then("the product quantity should be updated successfully")
//    public void product_quantity_updated() {
//        lastResponse.then().statusCode(200);
//    }
//
//    @Given("the basket contains the following products:")
//    public void basket_contains_products(String docString) throws Exception {
//        var items = readJsonRef(docString, new TypeReference<List<BasketItem>>() {
//        });
//        items.forEach(i -> given().contentType("application/json").body(i).post("/basket").then().statusCode(201));
//    }
//
//    @When("I clear the basket")
//    public void clear_the_basket() {
//        lastResponse = given().delete("/basket");
//    }
//
//    @Then("the basket should be empty")
//    public void basket_should_be_empty() {
//        given().get("/basket").then().body("size()", is(0));
//    }
//
//    @When("I view the basket contents")
//    public void view_basket_contents() {
//        lastResponse = given().get("/basket");
//    }
//
//    @Then("I should see the following products in the basket:")
//    public void i_should_see_products_in_basket(String docString) throws Exception {
//        var expected = readJsonRef(docString, new TypeReference<List<BasketItem>>() {
//        });
//        var actual = lastResponse.jsonPath().getList("", BasketItem.class);
//        assertThat(actual, equalTo(expected));
//    }
//
//    @When("I calculate the total price of the basket")
//    public void calculate_total_price() {
//        var items = given().get("/basket").jsonPath().getList("", BasketItem.class);
//        var total = items.stream().map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
//        // symulacja: zapisujemy w nagłówku jako echo
//        lastResponse = given().header("X-Total", total).get("/basket");
//    }
//
//    @Then("the total price should be {double}")
//    public void total_price_should_be(Double expected) {
//        var items = lastResponse.jsonPath().getList("", BasketItem.class);
//        var actual = items.stream().map(i -> i.price().multiply(BigDecimal.valueOf(i.quantity())))
//                .reduce(BigDecimal.ZERO, BigDecimal::add).doubleValue();
//        assertThat(actual, closeTo(expected, 0.01));
//    }
//
//    @Given("the basket is empty")
//    public void basket_is_empty() {
//        given().delete("/basket");
//    }
//
//    @When("I attempt to proceed to checkout")
//    public void attempt_checkout_empty() {
//        var req = new CheckoutRequest(new ShippingDetails("n", "a", "p"),
//                new PaymentDetails("4111111111111111", "12/30", "123"));
//        lastResponse = given().contentType("application/json").body(req).post("/checkout");
//    }
//
//    public record CheckoutRequest(ShippingDetails shipping, PaymentDetails payment) {
//    }
//
//    @Then("I should see an error message indicating the basket is empty")
//    public void error_basket_empty() {
//        lastResponse.then().statusCode(400).body("message", containsString("Basket is empty"));
//    }
//
//    @And("I have provided the following shipping details:")
//    public void provided_shipping_details(String docString) throws Exception {
//        lastShippingDetails = readJson(docString, ShippingDetails.class);
//    }
//
//    @When("I proceed to checkout with the following payment details:")
//    public void proceed_checkout_with_payment(String docString) throws Exception {
//        var payment = readJson(docString, PaymentDetails.class);
//        var shipping = lastShippingDetails != null ? lastShippingDetails
//                : new ShippingDetails("John Doe", "123 Main St, Anytown, USA", "555-1234");
//        var req = new CheckoutRequest(shipping, payment);
//        lastResponse = given().contentType("application/json").body(req).post("/checkout");
//    }
//
//    @Then("the checkout should be completed successfully")
//    public void checkout_completed_successfully() {
//        lastResponse.then().statusCode(201).body("status", equalTo("Processing"));
//    }
//
//    @And("I should receive an order confirmation")
//    public void receive_order_confirmation() {
//        lastResponse.then().body("id", notNullValue());
//    }
//
//    @Then("I should see an error message indicating invalid payment details")
//    public void error_invalid_payment_details() {
//        lastResponse.then().statusCode(400).body("message", containsString("Invalid payment details"));
//    }
//
//    @And("the product with id {int} has only {int} units in stock")
//    public void product_has_only_units_in_stock(Integer id, Integer stock) throws Exception {
//        // dodaj produkt z odpowiednim stockiem
//        var product = new Product(id.longValue(), "p", "d", new BigDecimal("1.00"), stock);
//        given().contentType("application/json").body(product).post("/products");
//        given().contentType("application/json").body(product).put("/products/{id}", id);
//    }
//
//    @Then("I should see an error message indicating insufficient stock for the product with id {int}")
//    public void error_insufficient_stock_for_product(Integer id) {
//        lastResponse.then().statusCode(400).body("message",
//                containsString("Insufficient stock for product with id %d".formatted(id)));
//    }
//
//    // Order management
//    @Given("the following orders exist:")
//    public void following_orders_exist(String docString) throws Exception {
//        var orders = readJsonRef(docString, new TypeReference<List<Order>>() {
//        });
//        orders.forEach(orderService::save);
//    }
//
//    @When("I view all orders")
//    public void view_all_orders() {
//        lastResponse = given().get("/orders");
//    }
//
//    @Then("I should see a list of all orders with their details")
//    public void see_list_of_all_orders() {
//        lastResponse.then().statusCode(200).body("size()", greaterThan(0));
//    }
//
//    @Given("an order with the following details exists:")
//    public void an_order_with_details_exists(String docString) throws Exception {
//        var order = readJson(docString, Order.class);
//        orderService.save(order);
//    }
//
//    // Basket insufficient stock scenario
//    @When("I try to add {int} units of the product with id {int} to the basket")
//    public void i_try_to_add_units_of_the_product_with_id_to_the_basket(Integer qty, Integer id) {
//        // Pobierz produkt, aby wypełnić nazwę i cenę
//        var product = given().get("/products/{id}", id).as(Product.class);
//        var item = new BasketItem(id.longValue(), product.name(), product.price(), qty);
//        lastResponse = given().contentType("application/json").body(item).post("/basket");
//    }
//
//    @Then("I should see an error message indicating insufficient stock")
//    public void i_should_see_an_error_message_indicating_insufficient_stock() {
//        lastResponse.then().statusCode(400).body("message", containsString("Insufficient stock"));
//    }
//
//    @When("I view the details of the order with id {int}")
//    public void view_order_details(Integer id) {
//        lastResponse = given().get("/orders/{id}", id);
//    }
//
//    @Then("I should see the complete details of the order including items, quantities, and prices")
//    public void see_complete_order_details() {
//        lastResponse.then().statusCode(200).body("items.size()", greaterThan(0));
//    }
//
//    @When("I ship the order with id {int}")
//    public void ship_order(Integer id) {
//        lastResponse = given().post("/orders/{id}/ship", id);
//    }
//
//    @Then("the order should be marked as shipped successfully")
//    public void order_marked_shipped() {
//        lastResponse.then().statusCode(200).body("status", equalTo("Shipped"));
//    }
//
//    @And("I should see the order status as \"Shipped\" when I view the order details")
//    public void see_order_status_shipped() {
//        var id = lastResponse.jsonPath().getLong("id");
//        given().get("/orders/{id}", id).then().body("status", equalTo("Shipped"));
//    }
//
//    @When("I attempt to ship the order with id {int}")
//    public void attempt_ship_order(Integer id) {
//        lastResponse = given().post("/orders/{id}/ship", id);
//    }
//
//    @Then("I should see an error message indicating the order has already been shipped")
//    public void error_already_shipped() {
//        lastResponse.then().statusCode(400).body("message", containsString("already shipped"));
//    }
//
//    @When("I attempt to cancel the order with id {int}")
//    public void attempt_cancel_order(Integer id) {
//        lastResponse = given().post("/orders/{id}/cancel", id);
//    }
//
//    @Then("I should see an error message indicating the order cannot be cancelled as it has already been shipped")
//    public void error_cannot_cancel_shipped() {
//        lastResponse.then().statusCode(400).body("message", containsString("cannot be cancelled"));
//    }
//
//    @When("I cancel the order with id {int}")
//    public void cancel_order(Integer id) {
//        lastResponse = given().post("/orders/{id}/cancel", id);
//    }
//
//    @Then("the order should be cancelled successfully")
//    public void order_cancelled_successfully() {
//        lastResponse.then().statusCode(200).body("status", equalTo("Cancelled"));
//    }
//
//    @And("I should see the order status as \"Cancelled\" when I view the order details")
//    public void see_order_status_cancelled() {
//        var id = lastResponse.jsonPath().getLong("id");
//        given().get("/orders/{id}", id).then().body("status", equalTo("Cancelled"));
//    }
//
//    @Then("I should see an error message indicating the order has been cancelled and cannot be shipped")
//    public void error_order_cancelled_cannot_ship() {
//        lastResponse.then().statusCode(400).body("message", containsString("has been cancelled"));
//    }
//}
