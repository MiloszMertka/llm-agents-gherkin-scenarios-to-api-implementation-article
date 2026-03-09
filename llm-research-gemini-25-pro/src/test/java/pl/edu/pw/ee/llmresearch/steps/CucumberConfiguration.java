package pl.edu.pw.ee.llmresearch.steps;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;

@Configuration
public class CucumberConfiguration {

    @Bean
    @Scope("cucumber-glue")
    public TestContext testContext() {
        return new TestContext();
    }
}
