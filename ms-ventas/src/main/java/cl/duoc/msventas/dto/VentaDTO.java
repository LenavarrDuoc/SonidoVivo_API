package cl.duoc.msventas.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({"idVenta", "codigoSeguimiento", "idUsuario", "subtotal", "iva", "total", "estadoEnvio", "fechaVenta", "usuarioInfo", "items"})
@Schema(name = "VentaDTO", description = "DTO general de venta con información consolidada")
public class VentaDTO {

    @Schema(description = "Identificador único de la venta", example = "1")
    private Integer idVenta;

    @Schema(description = "Código alfanumérico único para seguimiento del pedido", example = "VTA-A1B2C3D4")
    private String codigoSeguimiento;

    @Schema(description = "Identificador único del usuario comprador", example = "1")
    private Integer idUsuario;

    @Schema(description = "Monto subtotal neto de la venta en pesos chilenos (CLP)", example = "499980")
    private Integer subtotal;

    @Schema(description = "Monto correspondiente al IVA (19%) en pesos chilenos (CLP)", example = "94996")
    private Integer iva;

    @Schema(description = "Monto total de la venta en pesos chilenos (CLP)", example = "594976")
    private Integer total;

    @Schema(description = "Estado logístico actual del envío", example = "Registrado")
    private String estadoEnvio;

    @Schema(description = "Fecha formateada de la venta", example = "16/11/2026 14:30:00")
    private String fechaVenta;

    @Schema(description = "Información enriquecida del usuario comprador")
    private UsuarioResponseDTO usuarioInfo;

    @Schema(description = "Listado de detalles de ítems comprados")
    private List<VentaDetalleDTO> items;
}
