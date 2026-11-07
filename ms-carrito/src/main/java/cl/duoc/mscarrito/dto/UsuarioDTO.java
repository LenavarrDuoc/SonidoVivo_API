package cl.duoc.mscarrito.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDTO {
    private Integer idUsuario;
    private String run;
    private String pnombre;
    private String snombre;
    private String apaterno;
    private String amaterno;
    private String correo;
    private String fechaNacimiento;
    private String direccion;
    private String comuna;
    private String fechaRegistro;
    private String nombreRol;
    private String nombreEstilo;
    private String nombreCategoriaInst;
}
