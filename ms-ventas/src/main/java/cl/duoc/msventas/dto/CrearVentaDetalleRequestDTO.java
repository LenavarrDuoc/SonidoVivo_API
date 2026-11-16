package cl.duoc.msventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Schema(description = "Solicitud para registrar una línea de detalle de venta")
@Data
public class CrearVentaDetalleRequestDTO {

    @Schema(description = "ID del producto a comprar", example = "1")
    @NotNull(message = "El ID del producto es obligatorio")
    private Integer idProducto;

    @Schema(description = "Cantidad de unidades del producto", example = "2", minimum = "1")
    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    private Integer cantidad;
}
