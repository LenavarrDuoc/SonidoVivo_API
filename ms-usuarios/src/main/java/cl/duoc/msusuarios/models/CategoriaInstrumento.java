package cl.duoc.msusuarios.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CATEGORIAS_INSTRUMENTOS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaInstrumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria_inst")
    private Integer idCategoriaInst;

    @Column(name = "nombre_categoria_inst", length = 100, nullable = false, unique = true)
    private String nombreCategoriaInst;
}