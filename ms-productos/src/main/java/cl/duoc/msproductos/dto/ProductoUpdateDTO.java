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
    private String nombre;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    @NotEmpty(message = "Debe ingresar al menos una característica")
    private List<String> caracteristicas;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 1, message = "El precio debe ser mayor a 0")
    private Integer precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stock;

    @NotBlank(message = "La URI de la imagen es obligatoria")
    private String imagenUri;

    @NotNull(message = "Debe especificar si el producto está activo")
    private Boolean activo;

    @NotNull(message = "Debe seleccionar una categoría de producto")
    private Integer idCategoriaProducto;
}