package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
public class UsuarioInputDTO {

    @NotBlank(message = "El RUN no puede estar vacío")
    @Pattern(regexp = "^[0-9]+-[0-9kK]{1}$", message = "El RUN debe contener solo números, guión y dígito verificador")
    @Size(min = 9, max = 10, message = "El RUN debe tener entre 9 y 10 caracteres")
    private String run;

    @NotBlank(message = "El primer nombre es obligatorio")
    @Size(min = 3, message = "El primer nombre debe tener al menos 3 caracteres")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]+$", message = "El nombre debe contener solo letras y espacios")
    private String pnombre;

    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]*$", message = "El segundo nombre debe contener solo letras y espacios")
    private String snombre;

    @NotBlank(message = "El apellido paterno es obligatorio")
    @Size(min = 3, message = "El apellido paterno debe tener al menos 3 caracteres")
    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]+$", message = "El apellido paterno debe contener solo letras y espacios")
    private String apaterno;

    @Pattern(regexp = "^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s]*$", message = "El apellido materno debe contener solo letras y espacios")
    private String amaterno;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "Debe ingresar un correo válido")
    @Pattern(regexp = "^.*\\.(com|cl|org)$", message = "El dominio del correo debe terminar en .com, .cl o .org")
    private String correo;

    // AQUI ESTÁ EL CAMBIO: Recibimos texto plano, validamos que sea segura
    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$",
            message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
    private String password;

    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "Debe ingresar una fecha de nacimiento inferior a la fecha actual")
    private LocalDate fechaNacimiento;

    @NotBlank(message = "La dirección es obligatoria")
    private String direccion;

    @NotBlank(message = "La comuna es obligatoria")
    private String comuna;

    @NotNull(message = "Debe seleccionar un rol")
    private Integer idRol;

    private Integer idEstilo;
    private Integer idCategoriaInst;
}