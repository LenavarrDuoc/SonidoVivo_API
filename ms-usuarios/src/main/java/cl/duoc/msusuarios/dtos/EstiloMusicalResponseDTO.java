package cl.duoc.msusuarios.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "EstiloMusicalResponseDTO", description = "Respuesta con los datos del estilo musical")
public class EstiloMusicalResponseDTO {

    @Schema(description = "Identificador único del estilo musical", example = "1")
    private Integer idEstilo;

    @Schema(description = "Nombre del estilo musical", example = "Rock Clásico")
    private String nombreEstilo;
}
