package com.example.apiuser.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracao do Swagger / OpenAPI 3.0.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiUserOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Usuarios (api-user)")
                        .description("API REST de gerenciamento de usuarios construida com Java 21, "
                                + "Spring Boot e Clean Architecture. Persistencia em PostgreSQL via JDBC puro.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipe api-user")
                                .email("contato@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
