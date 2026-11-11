package cl.duoc.mscarrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(name = "CarritoInputDTO", description = "Payload para la inicialización o consulta de carrito para un usuario")
public class CarritoInputDTO {

    @NotNull(message = "El ID del usuario es obligatorio")
    @Schema(description = "Identificador único del usuario dueño del carrito", example = "1")
    private Integer idUsuario;
}
