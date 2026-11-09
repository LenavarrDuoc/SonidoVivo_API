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

    private Integer idRol;
    private String nombreRol;
}