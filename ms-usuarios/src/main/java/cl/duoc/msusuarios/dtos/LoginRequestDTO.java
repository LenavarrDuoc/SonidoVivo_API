package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonPropertyOrder({
        "correo",
        "password"
})
@Schema(name = "LoginRequestDTO", description = "Payload para la autenticación de usuarios con correo y contraseña")
public class LoginRequestDTO {

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Debe ingresar un correo válido")
    @Schema(description = "Correo electrónico registrado del usuario", example = "juan.perez@example.com")
    private String correo;

    @NotBlank(message = "La contraseña es obligatoria")
    @Schema(description = "Contraseña de acceso del usuario", example = "ClaveSegura123!")
    private String password;
}
