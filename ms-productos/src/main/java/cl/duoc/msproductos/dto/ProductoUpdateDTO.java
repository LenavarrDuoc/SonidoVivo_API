package cl.duoc.msproductos.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({
        "nombre",
        "descripcion",
        "caracteristicas",
        "precio",
        "stock",
        "imagenUri",
        "activo",
        "idCategoriaProducto"
})
@Schema(name = "ProductoUpdateDTO", description = "Payload para la actualización de un producto existente")
public class ProductoUpdateDTO {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Schema(description = "Nombre del producto", example = "Guitarra Eléctrica SV-Strat 01 Pro")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Schema(description = "Descripción detallada del producto", example = "Versión mejorada con pastillas profesionales y cuerpo de aliso.")
    private String descripcion;

    @NotEmpty(message = "Debe ingresar al menos una característica")
    @Schema(
            description = "Listado de características clave del producto",
            example = "[\"Cuerpo de madera maciza de aliso seleccionado.\", \"Mástil de arce con perfil ergonómico en C moderno.\"]"
    )
    private List<String> caracteristicas;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor a 0")
    @Schema(description = "Costo del producto en pesos chilenos (CLP)", example = "279990")
    private Integer precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Schema(description = "Cantidad disponible en inventario", example = "15")
    private Integer stock;

    //@NotBlank(message = "La URI de la imagen es obligatoria")
    @Schema(description = "URI o enlace a la imagen del producto", example = "http://localhost:9000/productos/guitarra-sv-strat-classic.png")
    private String imagenUri;

    @NotNull(message = "Debe especificar si el producto está activo")
    @Schema(description = "Estado de activación del producto", example = "true")
    private Boolean activo;

    @NotNull(message = "Debe seleccionar una categoría de producto")
    @Schema(description = "ID de la categoría a la cual pertenece el producto", example = "1")
    private Integer idCategoriaProducto;
}
