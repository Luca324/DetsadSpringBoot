package com.example.detsad.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Kindergarden System Api",
                description = "API системы детского сада",
                version = "1.0.0"

        )
)
@Configuration
public class OpenApiConfig {
    // Конфигурация для Swagger
}
