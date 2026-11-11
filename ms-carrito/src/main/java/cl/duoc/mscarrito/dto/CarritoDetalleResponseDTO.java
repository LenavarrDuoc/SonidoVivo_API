package cl.duoc.mscarrito.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({"idCarritoItem", "idProducto", "cantidad", "precioUnitario", "subtotal", "productoInfo"})
@Schema(name = "CarritoDetalleResponseDTO", description = "Respuesta con el detalle de un ítem en el carrito, subtotales y datos del producto")
public class CarritoDetalleResponseDTO {

    @Schema(description = "Identificador único del ítem en el carrito", example = "1")
    private Integer idCarritoItem;

    @Schema(description = "Identificador único del producto agregado", example = "1")
    private Integer idProducto;

    @Schema(description = "Cantidad seleccionada de unidades del producto", example = "2")
    private Integer cantidad;

    @Schema(description = "Precio unitario del producto congelado al momento de la consulta en pesos chilenos (CLP)", example = "249990")
    private Integer precioUnitario; // Agregado para mantener precio congelado al momento de realizar la query

    @Schema(description = "Monto subtotal de la línea de producto (precioUnitario * cantidad) en CLP", example = "499980")
    private Integer subtotal;

    @Schema(description = "Información detallada del producto desde el catálogo")
    private ProductoResponseDTO productoInfo;
}
