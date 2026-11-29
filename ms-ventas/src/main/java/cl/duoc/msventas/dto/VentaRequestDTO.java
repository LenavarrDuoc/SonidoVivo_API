package cl.duoc.msventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "Objeto para solicitar la creación de una nueva venta")
@Data
public class VentaRequestDTO {

    @Schema(description = "ID del usuario que realiza la compra", example = "3")
    @NotNull(message = "El ID del usuario es obligatorio")
    private Integer idUsuario;
}
