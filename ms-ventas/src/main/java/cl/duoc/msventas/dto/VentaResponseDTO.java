package cl.duoc.msventas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VentaResponseDTO {
    private Integer idVenta;
    private String codigoSeguimiento;
    private Integer idUsuario;
    private Integer subtotal;
    private Integer iva;
    private Integer total;
    private String estadoEnvio;
    private String fechaVenta; // ("dd/MM/yyyy HH:mm:ss")

    // Información enriquecida obtenida desde ms-usuarios
    private UsuarioResponseDTO usuarioInfo;

    // Lista de detalles de la venta
    private List<VentaDetalleResponseDTO> items;
}