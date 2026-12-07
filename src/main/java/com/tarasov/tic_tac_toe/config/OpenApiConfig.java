package com.tarasov.tic_tac_toe.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Описание REST-части API для Swagger UI.
 *
 * Схема безопасности одна на весь документ: JWT в заголовке Authorization.
 * Благодаря этому в Swagger UI появляется кнопка Authorize, и эндпоинты
 * можно вызывать вживую, не подставляя заголовок руками.
 *
 * STOMP-часть здесь не описана — она в docs/stomp-protocol.md.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI ticTacToeOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tic-Tac-Toe API")
                        .version("0.0.1")
                        .description("""
                                HTTP-команды: регистрация, лобби, приглашения.

                                События игры (старт партии, ходы, ошибки) приходят по STOMP —
                                см. docs/stomp-protocol.md.
                                """))
                .components(new Components()
                        .addSecuritySchemes(BEARER_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
