package com.codereview.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI metadata for the generated Swagger UI ({@code /swagger-ui.html}) and
 * spec ({@code /v3/api-docs}).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI analysisApi() {
        return new OpenAPI().info(new Info()
                .title("AI Code Review – Analysis API")
                .description("Static analysis of Java source code. Submit a snippet and "
                        + "receive a structured report of code-quality and security issues.")
                .version("1.0.0")
                .contact(new Contact().name("Code Review Platform"))
                .license(new License().name("Apache-2.0")));
    }
}
