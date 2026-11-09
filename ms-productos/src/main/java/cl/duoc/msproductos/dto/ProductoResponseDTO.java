package cl.duoc.msproductos.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({
        "id",
        "nombre",
        "descripcion",
        "caracteristicas",
        "precio",
        "stock",
        "imagenUri",
        "activo",
        "fechaCreacion",
        "categoriaProducto"
})
@Schema(name = "ProductoResponseDTO", description = "Respuesta detallada con la información del producto")
public class ProductoResponseDTO {

    private Integer id;
    private String nombre;
    private String descripcion;
    private List<String> caracteristicas;
    private Integer precio;
    private Integer stock;
    private String imagenUri;
    private String activo; // "Disponible" o "No disponible"
    private String fechaCreacion;
    private String categoriaProducto;
}