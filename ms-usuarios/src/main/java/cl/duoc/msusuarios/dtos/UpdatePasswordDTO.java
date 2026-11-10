package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
public class UpdatePasswordDTO {

    @NotBlank(message = "Debe ingresar su contraseña actual")
    private String passwordActual;

    @NotBlank(message = "La nueva contraseña es obligatoria")
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$",
            message = "La nueva contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número"
    )
    private String nuevaPassword;
}