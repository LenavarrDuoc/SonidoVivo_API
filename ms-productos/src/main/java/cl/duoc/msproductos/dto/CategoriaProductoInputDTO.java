package cl.duoc.msproductos.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({"nombreCategoriaProd"})
@Schema(name = "CategoriaProductoInputDTO", description = "Payload para la creación de una nueva categoría de producto")
public class CategoriaProductoInputDTO {

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre de la categoría debe tener entre 3 y 50 caracteres")
    @Schema(description = "Nombre de la categoría", example = "Instrumentos de Viento")
    private String nombreCategoriaProd;
}