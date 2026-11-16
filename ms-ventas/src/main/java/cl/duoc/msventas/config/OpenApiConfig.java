package cl.duoc.msventas.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Microservicio de Ventas - SonidoVivo API",
                version = "1.0.0",
                description = "API para la gestión y orquestación de ventas, generación de códigos de seguimiento y estados logísticos de SonidoVivo."
        )
)
public class OpenApiConfig {
}
