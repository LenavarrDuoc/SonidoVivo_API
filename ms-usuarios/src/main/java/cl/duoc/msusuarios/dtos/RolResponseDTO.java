package cl.duoc.msusuarios.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "RolResponseDTO", description = "Respuesta con los datos del rol")
public class RolResponseDTO {

    @Schema(description = "Identificador único del rol", example = "1")
    private Integer idRol;

    @Schema(description = "Nombre descriptivo del rol", example = "ROLE_ADMIN")
    private String nombreRol;
}
