package cl.duoc.mscarrito.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({"idCarritoItem", "idProducto", "cantidad", "precioUnitario", "subtotal", "productoInfo"})
public class CarritoDetalleResponseDTO {
    private Integer idCarritoItem;
    private Integer idProducto;
    private Integer cantidad;
    private Integer precioUnitario; // Agregado para mantener precio congelado al momento de realizar la query
    private Integer subtotal;
    private ProductoResponseDTO productoInfo;
}