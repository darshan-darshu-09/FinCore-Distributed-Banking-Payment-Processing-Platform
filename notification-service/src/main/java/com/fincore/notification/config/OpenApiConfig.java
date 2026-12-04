package com.fincore.notification.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI notificationOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("FinCore Notification Service API")
                .version("1.0.0")
                .description("Kafka event consumer and transaction notification management"));
    }
}