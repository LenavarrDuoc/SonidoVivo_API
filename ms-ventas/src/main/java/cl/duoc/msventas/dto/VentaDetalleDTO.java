package cl.duoc.msventas.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"idDetalle", "idProducto", "precioUnitario", "cantidad", "subtotalLinea", "productoInfo"})
@Schema(name = "VentaDetalleDTO", description = "DTO para el detalle de producto en venta")
public class VentaDetalleDTO {

    @Schema(description = "Identificador único de la línea de detalle", example = "1")
    private Integer idDetalle;

    @Schema(description = "Identificador único del producto comprado", example = "1")
    private Integer idProducto;

    @Schema(description = "Precio unitario del producto al momento de la compra en CLP", example = "249990")
    private Integer precioUnitario;

    @Schema(description = "Cantidad de unidades compradas", example = "2")
    private Integer cantidad;

    @Schema(description = "Subtotal de la línea en CLP", example = "499980")
    private Integer subtotalLinea;

    @Schema(description = "Información enriquecida del producto")
    private ProductoResponseDTO productoInfo;
}
