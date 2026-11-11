package cl.duoc.mscarrito.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
public class CarritoResponseDTO {
    private Integer idCarrito;
    private Integer idUsuario;
    private String fechaActualizacion;
    private Integer totalItems;
    private Integer subtotal;
    private Integer iva;
    private Integer total;
    private UsuarioResponseDTO usuarioInfo;
    private List<CarritoDetalleResponseDTO> items;
}
