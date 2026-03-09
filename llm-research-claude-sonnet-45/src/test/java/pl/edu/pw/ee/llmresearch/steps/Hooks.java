package pl.edu.pw.ee.llmresearch.steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.restassured.RestAssured;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.test.web.server.LocalServerPort;

import static io.restassured.RestAssured.given;

@RequiredArgsConstructor
public class Hooks {

    @LocalServerPort
    private Integer port;

    @Before
    public void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    @After
    public void tearDown() {
        RestAssured.port = port;

        // Clear basket after each scenario
        try {
            given()
                    .when()
                    .delete("/api/basket");
        } catch (Exception e) {
            // Ignore if basket is already empty
        }
    }
}
