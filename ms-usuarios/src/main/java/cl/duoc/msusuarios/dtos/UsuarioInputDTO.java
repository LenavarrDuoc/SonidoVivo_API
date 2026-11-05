package cl.duoc.msusuarios.dtos;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioInputDTO {
    private String run;
    private String pnombre;
    private String snombre;
    private String apaterno;
    private String amaterno;
    private String correo;
    private String passwordHash;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String comuna;

    // Solo recibe IDs para mapear las relaciones
    private Integer idRol;
    private Integer idEstilo;
    private Integer idCategoriaInst;
}