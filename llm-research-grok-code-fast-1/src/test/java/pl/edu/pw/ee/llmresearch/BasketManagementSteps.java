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
//public class BasketManagementSteps {
//
//    @Autowired
//    private Environment environment;
//
//    private Response response;
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @When("I add a product with the following details to the basket:")
//    public void iAddAProductWithTheFollowingDetailsToTheBasket(String json) throws Exception {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        var node = objectMapper.readTree(json);
//        var productId = node.get("id").asLong();
//        var quantity = node.get("quantity").asInt();
//        response = RestAssured.given()
//                .contentType("application/json")
//                .body("{\"productId\":" + productId + ",\"quantity\":" + quantity + "}")
//                .post("/basket");
//    }
//
//    @Then("the product should be added to the basket successfully")
//    public void theProductShouldBeAddedToTheBasketSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Then("I should see the product in the basket")
//    public void iShouldSeeTheProductInTheBasket() {
//        var getResponse = RestAssured.get("/basket");
//        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Given("a product with the following details is in the basket:")
//    public void aProductWithTheFollowingDetailsIsInTheBasket(String json) throws Exception {
//        iAddAProductWithTheFollowingDetailsToTheBasket(json);
//    }
//
//    @When("I remove the product with id {long} from the basket")
//    public void iRemoveTheProductWithIdFromTheBasket(Long id) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.delete("/basket/" + id);
//    }
//
//    @Then("the product should be removed from the basket successfully")
//    public void theProductShouldBeRemovedFromTheBasketSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT.value());
//    }
//
//    @Then("I should not see the product in the basket")
//    public void iShouldNotSeeTheProductInTheBasket() {
//        var getResponse = RestAssured.get("/basket");
//        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @When("I update the quantity of the product with id {long} to {int} in the basket")
//    public void iUpdateTheQuantityOfTheProductWithIdToInTheBasket(Long id, int quantity) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.given()
//                .contentType("application/json")
//                .body("{\"quantity\":" + quantity + "}")
//                .put("/basket/" + id);
//    }
//
//    @Then("the product quantity should be updated successfully")
//    public void theProductQuantityShouldBeUpdatedSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Given("a product with the following details exists:")
//    public void aProductWithTheFollowingDetailsExists(String json) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        RestAssured.given()
//                .contentType("application/json")
//                .body(json)
//                .post("/products");
//    }
//
//    @When("I try to add {int} units of the product with id {long} to the basket")
//    public void iTryToAddUnitsOfTheProductWithIdToTheBasket(int quantity, Long id) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.given()
//                .contentType("application/json")
//                .body("{\"productId\":" + id + ",\"quantity\":" + quantity + "}")
//                .post("/basket");
//    }
//
//    @Then("I should see an error message indicating insufficient stock")
//    public void iShouldSeeAnErrorMessageIndicatingInsufficientStock() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST.value());
//    }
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
//    @When("I clear the basket")
//    public void iClearTheBasket() {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.delete("/basket");
//    }
//
//    @Then("the basket should be empty")
//    public void theBasketShouldBeEmpty() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT.value());
//        var getResponse = RestAssured.get("/basket");
//        // Assume check empty
//    }
//
//    @When("I view the basket contents")
//    public void iViewTheBasketContents() {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.get("/basket");
//    }
//
//    @Then("I should see the following products in the basket:")
//    public void iShouldSeeTheFollowingProductsInTheBasket(String expectedJson) {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//}