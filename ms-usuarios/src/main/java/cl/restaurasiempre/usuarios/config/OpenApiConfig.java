package cl.restaurasiempre.usuarios.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Configura Swagger y el esquema Bearer JWT para el microservicio de usuarios. */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "RestauraSiempre - Microservicio de Usuarios",
        version = "1.0",
        description = "API REST v1 para registro, login y renovación de tokens JWT (roles: ADMIN, VENDEDOR, CLIENTE)"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
