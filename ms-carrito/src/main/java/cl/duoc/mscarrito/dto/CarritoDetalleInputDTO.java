package cl.duoc.mscarrito.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(name = "CarritoDetalleInputDTO", description = "Payload para agregar un producto al carrito de compras")
public class CarritoDetalleInputDTO {

    @NotNull(message = "El ID del producto es obligatorio")
    @Schema(description = "Identificador único del producto a agregar", example = "1")
    private Integer idProducto;

    @NotNull(message = "La cantidad es obligatoria")
    @Min(value = 1, message = "La cantidad debe ser al menos 1")
    @Schema(description = "Cantidad de unidades del producto a agregar", example = "2")
    private Integer cantidad;
}
