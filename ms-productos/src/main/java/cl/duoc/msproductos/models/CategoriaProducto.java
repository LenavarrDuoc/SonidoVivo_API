package cl.duoc.msproductos.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CATEGORIAS_PRODUCTOS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaProducto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria_prod")
    private Integer idCategoriaProd;

    @Column(name = "nombre_categoria_prod", length = 50, nullable = false, unique = true)
    private String nombreCategoriaProd;
}