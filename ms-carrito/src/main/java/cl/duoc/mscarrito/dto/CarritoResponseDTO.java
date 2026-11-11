package cl.duoc.mscarrito.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({"idCarrito", "idUsuario", "fechaActualizacion", "totalItems", "subtotal", "iva", "total", "usuarioInfo", "items"})
@Schema(name = "CarritoResponseDTO", description = "Respuesta detallada del carrito de compras con montos calculados, usuario e ítems")
public class CarritoResponseDTO {

    @Schema(description = "Identificador único del carrito", example = "1")
    private Integer idCarrito;

    @Schema(description = "Identificador único del usuario dueño del carrito", example = "1")
    private Integer idUsuario;

    @Schema(description = "Fecha y hora de última actualización del carrito (formato String)", example = "2026-11-10 18:30:00")
    private String fechaActualizacion;

    @Schema(description = "Cantidad total de unidades de productos en el carrito", example = "3")
    private Integer totalItems;

    @Schema(description = "Monto subtotal de la compra sin impuestos en pesos chilenos (CLP)", example = "499980")
    private Integer subtotal;

    @Schema(description = "Monto correspondiente al impuesto al valor agregado (IVA 19%) en pesos chilenos (CLP)", example = "94996")
    private Integer iva;

    @Schema(description = "Monto total a pagar (subtotal + IVA) en pesos chilenos (CLP)", example = "594976")
    private Integer total;

    @Schema(description = "Información del usuario asociado al carrito")
    private UsuarioResponseDTO usuarioInfo;

    @Schema(description = "Listado de ítems y productos agregados al carrito")
    private List<CarritoDetalleResponseDTO> items;
}
