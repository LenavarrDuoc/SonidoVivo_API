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
@Schema(name = "ProductoInputDTO", description = "Payload para la creación de un nuevo producto")
public class ProductoInputDTO {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
    @Schema(description = "Nombre del producto", example = "Acordeón a Pianola SV-Concert 34")
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    @Schema(description = "Descripción detallada del producto", example = "Acordeón tradicional de 34 teclas y 72 bajos con acabado nacarado y estuche rígido.")
    private String descripcion;

    @NotEmpty(message = "Debe ingresar al menos una característica")
    @Schema(
            description = "Listado de características clave del producto",
            example = "[\"34 teclas de respuesta rápida y 72 bajos.\", \"5 registros en mano derecha para múltiples timbres.\"]"
    )
    private List<String> caracteristicas;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor a 0")
    @Schema(description = "Costo del producto en CLP", example = "589990")
    private Integer precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Schema(description = "Cantidad inicial disponible", example = "5")
    private Integer stock;

    //@NotBlank(message = "La URI de la imagen es obligatoria")
    @Schema(description = "Ruta o URL del recurso visual", example = "http://localhost:9000/productos/acordeon-sv.png")
    private String imagenUri;

    @NotNull(message = "Debe especificar si el producto está activo")
    @Schema(description = "Estado de disponibilidad del producto", example = "true")
    private Boolean activo;

    @NotNull(message = "Debe seleccionar una categoría de producto")
    @Schema(description = "ID de la categoría asociada", example = "3")
    private Integer idCategoriaProducto;
}
