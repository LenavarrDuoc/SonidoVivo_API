package cl.duoc.msusuarios.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "EstiloMusicalUpdateDTO", description = "Payload para la actualización de un estilo musical existente")
public class EstiloMusicalUpdateDTO {

    @NotBlank(message = "El nombre del estilo es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre del estilo debe tener entre 3 y 50 caracteres")
    @Schema(description = "Nuevo nombre del estilo musical", example = "Jazz Fusión")
    private String nombreEstilo;
}
