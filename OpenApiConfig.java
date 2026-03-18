package com.tradeapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Trade Opportunities API")
                        .version("1.0.0")
                        .description("""
                                Analyzes Indian market sectors and returns structured trade opportunity
                                reports powered by **Google Gemini AI** and **live web search**.

                                ## Quick Start
                                1. Call `POST /auth/token` to get a bearer token
                                2. Click **Authorize** and paste the token
                                3. Call `GET /analyze/{sector}` with a sector like `pharmaceuticals`
                                """)
                        .contact(new Contact()
                                .name("Trade Opportunities API")
                                .url("https://github.com/trade-opportunities-api")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local development")
                ))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token from POST /auth/token")));
    }
}
