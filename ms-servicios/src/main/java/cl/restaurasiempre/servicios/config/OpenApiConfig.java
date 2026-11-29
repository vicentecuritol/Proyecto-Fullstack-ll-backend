package cl.restaurasiempre.servicios.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Configura Swagger y el esquema Bearer JWT para el microservicio de servicios. */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "RestauraSiempre - Microservicio de Servicios",
        version = "1.0",
        description = "API REST v1 del catálogo de servicios técnicos de RestauraSiempre (lectura pública, escritura ADMIN)"))
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT")
public class OpenApiConfig {
}
