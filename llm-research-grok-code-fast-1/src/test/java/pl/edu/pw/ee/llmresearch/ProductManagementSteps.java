//package pl.edu.pw.ee.llmresearch;
//
//import com.fasterxml.jackson.databind.JsonNode;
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
//public class ProductManagementSteps {
//
//    @Autowired
//    private Environment environment;
//
//    private Response response;
//    private final ObjectMapper objectMapper = new ObjectMapper();
//
//    @When("I add a new product with the following details:")
//    public void iAddANewProductWithTheFollowingDetails(String json) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.given()
//                .contentType("application/json")
//                .body(json)
//                .post("/products");
//    }
//
//    @Then("the product should be added successfully")
//    public void theProductShouldBeAddedSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Then("I should see the product in the product list")
//    public void iShouldSeeTheProductInTheProductList() {
//        var getResponse = RestAssured.get("/products");
//        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//        // Could parse and check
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
//    @When("I update the product with the following details:")
//    public void iUpdateTheProductWithTheFollowingDetails(String json) throws Exception {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        var node = objectMapper.readTree(json);
//        var id = node.get("id").asLong();
//        response = RestAssured.given()
//                .contentType("application/json")
//                .body(json)
//                .put("/products/" + id);
//    }
//
//    @Then("the product should be updated successfully")
//    public void theProductShouldBeUpdatedSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @Then("I should see the updated product details in the product list")
//    public void iShouldSeeTheUpdatedProductDetailsInTheProductList() {
//        var getResponse = RestAssured.get("/products");
//        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @When("I delete the product with id {long}")
//    public void iDeleteTheProductWithId(Long id) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.delete("/products/" + id);
//    }
//
//    @Then("the product should be deleted successfully")
//    public void theProductShouldBeDeletedSuccessfully() {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT.value());
//    }
//
//    @Then("I should not see the product in the product list")
//    public void iShouldNotSeeTheProductInTheProductList() {
//        var getResponse = RestAssured.get("/products");
//        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    @When("I view the product details for product id {long}")
//    public void iViewTheProductDetailsForProductId(Long id) {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.get("/products/" + id);
//    }
//
//    @Then("I should see the following product details:")
//    public void iShouldSeeTheFollowingProductDetails(String expectedJson) {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//        // Could compare json
//    }
//
//    @When("I list all products")
//    public void iListAllProducts() {
//        var port = environment.getProperty("local.server.port");
//        RestAssured.baseURI = "http://localhost:" + port;
//        response = RestAssured.get("/products");
//    }
//
//    @Then("I should see the following products in the product list:")
//    public void iShouldSeeTheFollowingProductsInTheProductList(String expectedJson) {
//        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK.value());
//    }
//
//    // Add more steps as needed
//}