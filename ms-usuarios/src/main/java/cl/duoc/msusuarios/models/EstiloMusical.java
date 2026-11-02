package cl.duoc.msusuarios.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ESTILOS_MUSICALES")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstiloMusical {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estilo")
    private Integer idEstilo;

    @Column(name = "nombre_estilo", length = 50, nullable = false, unique = true)
    private String nombreEstilo;
}