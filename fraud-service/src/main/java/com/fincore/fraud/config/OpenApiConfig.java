package com.fincore.fraud.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI fraudOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("FinCore Fraud Detection Service API")
                .version("1.0.0")
                .description("Rule-based fraud evaluation returning APPROVED, REVIEW, or REJECTED"));
    }
}