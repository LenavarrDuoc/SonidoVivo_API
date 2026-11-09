package cl.duoc.msusuarios.dtos;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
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
public class UsuarioResponseDTO {
    private Integer idUsuario;
    private String run;
    private String pnombre;
    private String snombre;
    private String apaterno;
    private String amaterno;
    private String correo;
    private String fechaNacimiento; // Transformado a String
    private String direccion;
    private String comuna;
    private String fechaRegistro; // Transformado a String

    // Solo los nombres de las entidades relacionadas
    private String nombreRol;
    private String nombreEstilo;
    private String nombreCategoriaInst;
}