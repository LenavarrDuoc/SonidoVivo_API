package cl.duoc.mscarrito.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "CARRITO_DETALLE", uniqueConstraints = {
        @UniqueConstraint(name = "uq_carrito_producto", columnNames = {"id_carrito", "id_producto"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarritoDetalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_carrito_item")
    private Integer idCarritoItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_carrito", nullable = false)
    private Carrito carrito;

    @Column(name = "id_producto", nullable = false)
    private Integer idProducto;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;
}