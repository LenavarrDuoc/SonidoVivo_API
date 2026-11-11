package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({
        "passwordActual",
        "nuevaPassword"
})
@Schema(name = "UpdatePasswordDTO", description = "Payload para la actualización de contraseña de un usuario")
public class UpdatePasswordDTO {

    @NotBlank(message = "Debe ingresar su contraseña actual")
    @Schema(description = "Contraseña actual del usuario", example = "ClaveAntigua123!")
    private String passwordActual;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$",
            message = "La nueva contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número"
    )
    @Schema(description = "Nueva contraseña (mínimo 8 caracteres, al menos una mayúscula, una minúscula y un número)", example = "NuevaClave456!")
    private String nuevaPassword;
}
