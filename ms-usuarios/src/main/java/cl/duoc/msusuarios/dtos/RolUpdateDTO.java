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
@Schema(name = "RolUpdateDTO", description = "Payload para la actualización de un rol existente")
public class RolUpdateDTO {

    @NotBlank(message = "El nombre del rol es obligatorio")
    @Size(min = 3, max = 30, message = "El nombre del rol debe tener entre 3 y 30 caracteres")
    @Schema(description = "Nuevo nombre descriptivo del rol", example = "ROLE_SUPERVISOR")
    private String nombreRol;
}
