package cl.duoc.msventas.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Schema(description = "Objeto para actualizar el estado de una venta existente")
@Data
public class VentaUpdateDTO {

    @Schema(
            description = "Nuevo estado logístico de la venta",
            example = "Enviado",
            allowableValues = {"Registrado", "En Proceso", "Enviado", "Entregado"}
    )
    @NotBlank(message = "El estado del envío es obligatorio")
    @Size(max = 30, message = "El estado no puede exceder 30 caracteres")
    @Pattern(
            regexp = "^(?i)(Registrado|En Proceso|Enviado|Entregado)$",
            message = "Estado no válido. Los estados aceptados son: Registrado, En Proceso, Enviado, Entregado"
    )
    private String estadoEnvio;
}