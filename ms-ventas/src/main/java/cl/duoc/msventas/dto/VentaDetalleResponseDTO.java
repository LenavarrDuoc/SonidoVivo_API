package cl.duoc.msventas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentaDetalleResponseDTO {
    private Integer idDetalle;
    private Integer idProducto;
    private Integer precioUnitario;
    private Integer cantidad;
    private Integer subtotalLinea;

    // Información enriquecida obtenida desde ms-productos
    private ProductoResponseDTO productoInfo;
}