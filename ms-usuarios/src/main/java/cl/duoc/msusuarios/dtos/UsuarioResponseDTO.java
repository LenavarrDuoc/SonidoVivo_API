package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({
        "idUsuario",
        "run",
        "pnombre",
        "snombre",
        "apaterno",
        "amaterno",
        "correo",
        "fechaNacimiento",
        "direccion",
        "comuna",
        "fechaRegistro",
        "nombreRol",
        "nombreEstilo",
        "nombreCategoriaInst"
})
@Schema(name = "UsuarioResponseDTO", description = "Respuesta con los datos de un usuario y los nombres de sus entidades asociadas")
public class UsuarioResponseDTO {

    @Schema(description = "Identificador único del usuario", example = "1")
    private Integer idUsuario;

    @Schema(description = "RUN del usuario con guión y dígito verificador", example = "19876543-2")
    private String run;

    @Schema(description = "Primer nombre del usuario", example = "Juan")
    private String pnombre;

    @Schema(description = "Segundo nombre del usuario", example = "Carlos")
    private String snombre;

    @Schema(description = "Apellido paterno del usuario", example = "Pérez")
    private String apaterno;

    @Schema(description = "Apellido materno del usuario", example = "González")
    private String amaterno;

    @Schema(description = "Correo electrónico del usuario", example = "juan.perez@example.com")
    private String correo;

    @Schema(description = "Fecha de nacimiento en formato String (YYYY-MM-DD)", example = "1995-05-15")
    private String fechaNacimiento; // Transformado a String

    @Schema(description = "Dirección de residencia del usuario", example = "Av. Providencia 1234, Depto 501")
    private String direccion;

    @Schema(description = "Comuna de residencia del usuario", example = "Providencia")
    private String comuna;

    @Schema(description = "Fecha de registro en la plataforma (formato String)", example = "2026-03-01 10:15:30")
    private String fechaRegistro; // Transformado a String

    // Solo los nombres de las entidades relacionadas
    @Schema(description = "Nombre del rol asignado al usuario", example = "ROLE_CLIENTE")
    private String nombreRol;

    @Schema(description = "Nombre del estilo musical de preferencia", example = "Rock")
    private String nombreEstilo;

    @Schema(description = "Nombre de la categoría de instrumento de preferencia", example = "Cuerdas")
    private String nombreCategoriaInst;
}
