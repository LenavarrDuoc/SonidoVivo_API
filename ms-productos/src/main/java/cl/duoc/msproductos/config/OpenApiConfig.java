package cl.duoc.msproductos.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Microservicio de Productos - SonidoVivo API",
                version = "1.0.0",
                description = "API para la gestión del catálogo de productos y categorías de SonidoVivo."
        )
)
public class OpenApiConfig {
}
