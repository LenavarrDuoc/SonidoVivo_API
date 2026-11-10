package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

// ValidacionCorreoDTO.java
@JsonPropertyOrder({
        "correo"
})
@Schema(name = "ValidacionCorreoDTO", description = "Payload para comprobar la existencia o disponibilidad de un correo electrónico")
public record ValidacionCorreoDTO(
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "Formato de correo inválido")
        @Schema(description = "Dirección de correo electrónico a verificar", example = "juan.perez@example.com")
        String correo
) {}
