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

    @Schema(description = "Identificador único del producto", example = "1")
    private Integer id;

    @Schema(description = "Nombre del producto", example = "Guitarra Eléctrica SV-Strat 01")
    private String nombre;

    @Schema(description = "Descripción detallada del producto", example = "Guitarra eléctrica de diseño clásico, ideal para rock, blues y pop.")
    private String descripcion;

    @Schema(description = "Listado de características clave del producto")
    private List<String> caracteristicas;

    @Schema(description = "Costo del producto en pesos chilenos (CLP)", example = "249990")
    private Integer precio;

    @Schema(description = "Cantidad disponible en inventario", example = "10")
    private Integer stock;

    @Schema(description = "URI o enlace a la imagen del producto", example = "https://sonidovivo.cl/imagenes/guitarra.jpg")
    private String imagenUri;

    @Schema(description = "Estado de disponibilidad del producto ('Disponible' o 'No disponible')", example = "Disponible")
    private String activo; // "Disponible" o "No disponible"

    @Schema(description = "Fecha de registro del producto en catálogo", example = "05-11-2026")
    private String fechaCreacion;

    @Schema(description = "Nombre de la categoría a la que pertenece el producto", example = "Instrumentos de Cuerda")
    private String categoriaProducto;
}
