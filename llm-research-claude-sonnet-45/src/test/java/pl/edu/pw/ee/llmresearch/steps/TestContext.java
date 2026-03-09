package pl.edu.pw.ee.llmresearch.steps;

import io.cucumber.spring.ScenarioScope;
import io.restassured.response.Response;
import lombok.Data;
import org.springframework.stereotype.Component;
import pl.edu.pw.ee.llmresearch.dto.ProductDto;

@Component
@ScenarioScope
@Data
public class TestContext {
    private Response response;
    private ProductDto lastCreatedProduct;
}
