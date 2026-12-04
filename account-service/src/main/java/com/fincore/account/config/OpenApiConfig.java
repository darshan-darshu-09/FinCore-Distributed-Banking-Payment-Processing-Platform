package com.fincore.account.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI accountOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("FinCore Account Service API")
                .version("1.0.0")
                .description("Bank account lifecycle, balance retrieval with Redis caching, and atomic transfers"));
    }
}