package cl.duoc.mscarrito.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Microservicio de Carrito - SonidoVivo API",
                version = "1.0.0",
                description = "API para la gestión del carrito de compras, ítems agregados y cálculo de montos e impuestos de SonidoVivo."
        )
)
public class OpenApiConfig {
}
