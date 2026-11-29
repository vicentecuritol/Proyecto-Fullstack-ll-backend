package cl.restaurasiempre.pedidos.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Configura Swagger y el esquema Bearer JWT para el microservicio de pedidos. */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "RestauraSiempre - Microservicio de Pedidos",
        version = "1.0",
        description = "API REST v1 de órdenes y pedidos de RestauraSiempre (requiere token JWT)"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
