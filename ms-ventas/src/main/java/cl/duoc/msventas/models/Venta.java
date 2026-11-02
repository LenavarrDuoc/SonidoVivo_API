package cl.duoc.msventas.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "VENTAS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_venta")
    private Integer idVenta;

    @Column(name = "codigo_seguimiento", length = 20, nullable = false, unique = true)
    private String codigoSeguimiento;

    @Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    @Column(name = "subtotal", nullable = false)
    private Integer subtotal;

    @Column(name = "iva", nullable = false)
    private Integer iva;

    @Column(name = "total", nullable = false)
    private Integer total;

    @Column(name = "estado_envio", length = 30, nullable = false)
    private String estadoEnvio;

    @Column(name = "fecha_venta", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaVenta;
}