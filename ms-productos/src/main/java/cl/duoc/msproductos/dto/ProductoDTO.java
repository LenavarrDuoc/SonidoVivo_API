package cl.duoc.msproductos.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonPropertyOrder({"id", "nombre", "descripcion", "precio", "stock", "imagenUrl", "activo", "fechaCreacion", "categoriaProducto"})
@Schema(
        name = "ProductoDTO",
        description = "Representa un producto con su información principal y su categoría asociada."
)
public class ProductoDTO {

    @Schema(
            description = "Identificador único del producto",
            example = "1"
    )
    private Integer id;

    @Schema(
            description = "Nombre del producto",
            example = "Guitarra Eléctrica SV-Strat 01"
    )
    private String nombre;

    @Schema(
            description = "Descripción detallada del producto",
            example = "Guitarra eléctrica de diseño clásico, ideal para rock, blues y pop. Destaca por su versatilidad y por ofrecer una excelente opción para músicos que buscan comenzar o mejorar su experiencia con guitarra eléctrica."
    )
    private String descripcion;

    @Schema(
            description = "Listado de características del producto",
            example = """ 
                    [
                        "Diseño clásico y versátil.",
                        "Ideal para rock, blues y pop.",
                        "Pensada para músicos principiantes y usuarios con mayor experiencia.",
                        "Producto perteneciente al catálogo de Sonido Vivo."
                    ]
                    """
    )
    private List<String> caracteristicas;

    @Schema(
            description = "Costo del producto",
            example = "249990"
    )
    private Integer precio;

    @Schema(
            description = "Cántidad disponible del producto",
            example = "10"
    )
    private Integer stock;

    @Schema(
            description = "Identificador del recurso visual asociado al producto",
            example = "imgProducto1/https://imagen_url"
    )
    private String imagenUri;

    @Schema(
            description = "Disponibilidad del producto",
            example = "Disponible"
    )
    private String activo;

    @Schema(
            description = "Fecha de creación del producto",
            example = "05-11-2026"
    )
    private String fechaCreacion;

    @Schema(
            description = "Categoría asociada al producto",
            example = "Instrumentos musicales"
    )
    private String categoriaProducto;

}
