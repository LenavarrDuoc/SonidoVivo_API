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

    private Integer idEstilo;
    private String nombreEstilo;
}