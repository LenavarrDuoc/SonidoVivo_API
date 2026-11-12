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
public class VentaDTO {
    private Integer idVenta;
    private String codigoSeguimiento;
    private Integer idUsuario;
    private Integer subtotal;
    private Integer iva;
    private Integer total;
    private String estadoEnvio;

    // La fecha la pasamos como String ya formateada ("dd/MM/yyyy HH:mm:ss")
    private String fechaVenta;

    // Información enriquecida obtenida desde ms-usuarios
    private UsuarioResponseDTO usuarioInfo;

    // Lista de detalles de la venta
    private List<VentaDetalleDTO> items;
}