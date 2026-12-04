package com.productos.api.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productosOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API REST de Gestion de Productos")
                        .description("API REST con Arquitectura Hexagonal en Java 21 + Spring Boot, persistencia en PostgreSQL y almacenamiento privado de imagenes en Azure Blob Storage.")
                        .version("v1.0.0")
                        .contact(new Contact().name("Equipo de Desarrollo"))
                        .license(new License().name("MIT")));
    }
}
