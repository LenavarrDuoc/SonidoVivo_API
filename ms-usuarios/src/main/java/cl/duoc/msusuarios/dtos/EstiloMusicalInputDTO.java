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
@Schema(name = "EstiloMusicalInputDTO", description = "Payload para la creación de un nuevo estilo musical")
public class EstiloMusicalInputDTO {

    @NotBlank(message = "El nombre del estilo es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre del estilo debe tener entre 3 y 50 caracteres")
    @Schema(description = "Nombre del estilo musical", example = "Rock Clásico")
    private String nombreEstilo;
}