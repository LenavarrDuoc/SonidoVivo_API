package cl.duoc.msventas.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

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

    @NotBlank(message = "El código de seguimiento es obligatorio")
    @Size(max = 20, message = "El código de seguimiento no puede exceder 20 caracteres")
    @Column(name = "codigo_seguimiento", length = 20, nullable = false, unique = true)
    private String codigoSeguimiento;

    @NotNull(message = "El ID del usuario es obligatorio")
    @Column(name = "id_usuario", nullable = false)
    private Integer idUsuario;

    @NotNull(message = "El subtotal es obligatorio")
    @Min(value = 0, message = "El subtotal no puede ser negativo")
    @Column(name = "subtotal", nullable = false)
    private Integer subtotal;

    @NotNull(message = "El IVA es obligatorio")
    @Min(value = 0, message = "El IVA no puede ser negativo")
    @Column(name = "iva", nullable = false)
    private Integer iva;

    @NotNull(message = "El total es obligatorio")
    @Min(value = 0, message = "El total no puede ser negativo")
    @Column(name = "total", nullable = false)
    private Integer total;

    @NotBlank(message = "El estado del envío es obligatorio")
    @Size(max = 30, message = "El estado no puede exceder 30 caracteres")
    @Pattern(
            regexp = "^(?i)(Registrado|En Proceso|Enviado|Entregado)$",
            message = "Estado no válido. Los estados aceptados son: Registrado, En Proceso, Enviado, Entregado"
    )
    @Column(name = "estado_envio", length = 30, nullable = false)
    private String estadoEnvio;

    @Column(name = "fecha_venta", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaVenta;

    // Relación bidireccional agregada para facilitar el Mapper y consultas
    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VentaDetalle> detalles;
}