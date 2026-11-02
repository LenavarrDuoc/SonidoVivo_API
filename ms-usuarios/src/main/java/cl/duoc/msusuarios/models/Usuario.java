package cl.duoc.msusuarios.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "USUARIOS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "run", length = 12, nullable = false, unique = true)
    private String run;

    @Column(name = "pnombre", length = 50, nullable = false)
    private String pnombre;

    @Column(name = "snombre", length = 50)
    private String snombre;

    @Column(name = "apaterno", length = 50, nullable = false)
    private String apaterno;

    @Column(name = "amaterno", length = 50)
    private String amaterno;

    @Column(name = "correo", length = 100, nullable = false, unique = true)
    private String correo;

    @Column(name = "password_hash", length = 64, nullable = false)
    private String passwordHash;

    @Column(name = "fecha_nacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(name = "direccion", length = 80, nullable = false)
    private String direccion;

    @Column(name = "comuna", length = 50, nullable = false)
    private String comuna;

    @Column(name = "fecha_registro", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    // Relaciones (Foreign Keys)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_estilo")
    private EstiloMusical estiloMusical;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_categoria_inst")
    private CategoriaInstrumento categoriaInstrumento;
}