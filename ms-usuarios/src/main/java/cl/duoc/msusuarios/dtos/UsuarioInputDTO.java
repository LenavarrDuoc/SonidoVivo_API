package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({
        "run",
        "pnombre",
        "snombre",
        "apaterno",
        "amaterno",
        "correo",
        "password",
        "fechaNacimiento",
        "direccion",
        "comuna",
        "idRol",
        "idEstilo",
        "idCategoriaInst"
})
@Schema(name = "UsuarioInputDTO", description = "Payload requerido para el registro de un nuevo usuario")
public class UsuarioInputDTO {

    @NotBlank(message = "El RUN no puede estar vacío")
    @Pattern(regexp = "^[0-9]+-[0-9kK]{1}$", message = "El RUN debe contener solo números, guión y dígito verificador")
    @Size(min = 9, max = 10, message = "El RUN debe tener entre 9 y 10 caracteres")
    @Schema(description = "RUN chileno del usuario con guión y dígito verificador", example = "19876543-2")
    private String run;

    @NotBlank(message = "El primer nombre es obligatorio")
    @Size(min = 3, message = "El primer nombre debe tener al menos 3 caracteres")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]+$", message = "El nombre debe contener solo letras y espacios")
    @Schema(description = "Primer nombre del usuario", example = "Juan")
    private String pnombre;

    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]*$", message = "El segundo nombre debe contener solo letras y espacios")
    @Schema(description = "Segundo nombre del usuario (opcional)", example = "Carlos")
    private String snombre;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(min = 3, message = "El apellido paterno debe tener al menos 3 caracteres")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]+$", message = "El apellido paterno debe contener solo letras y espacios")
    @Schema(description = "Apellido paterno del usuario", example = "Pérez")
    private String apaterno;

    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]*$", message = "El apellido materno debe contener solo letras y espacios")
    @Schema(description = "Apellido materno del usuario (opcional)", example = "González")
    private String amaterno;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Debe ingresar un correo válido")
    @Pattern(regexp = "^.*\\.(com|cl|org)$", message = "El dominio del correo debe terminar en .com, .cl o .org")
    @Schema(description = "Correo electrónico válido terminado en .com, .cl o .org", example = "juan.perez@example.com")
    private String correo;

    // AQUI ESTÁ EL CAMBIO: Recibimos texto plano, validamos que sea segura
    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$",
            message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
    @Schema(description = "Contraseña en texto plano (mínimo 8 caracteres, al menos una mayúscula, minúscula y número)", example = "ClaveSegura123!")
    private String password;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "Debe ingresar una fecha de nacimiento inferior a la fecha actual")
    @Schema(description = "Fecha de nacimiento inferior a la fecha actual (YYYY-MM-DD)", example = "1995-05-15")
    private LocalDate fechaNacimiento;

    @NotBlank(message = "La dirección es obligatoria")
    @Schema(description = "Dirección de residencia del usuario", example = "Av. Providencia 1234, Depto 501")
    private String direccion;

    @NotBlank(message = "La comuna es obligatoria")
    @Schema(description = "Comuna de residencia del usuario", example = "Providencia")
    private String comuna;

    @NotNull(message = "Debe seleccionar un rol")
    @Schema(description = "Identificador del rol a asignar al usuario", example = "2")
    private Integer idRol;

    @Schema(description = "Identificador del estilo musical de preferencia (opcional)", example = "1")
    private Integer idEstilo;

    @Schema(description = "Identificador de la categoría de instrumento preferida (opcional)", example = "1")
    private Integer idCategoriaInst;
}
