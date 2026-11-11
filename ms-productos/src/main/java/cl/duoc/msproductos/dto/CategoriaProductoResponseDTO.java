package cl.duoc.msproductos.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonPropertyOrder({
        "idCategoriaProd",
        "nombreCategoriaProd"
})
@Schema(name = "CategoriaProductoResponseDTO", description = "Respuesta con los datos de la categoría de producto")
public class CategoriaProductoResponseDTO {

    @Schema(description = "Identificador único de la categoría de producto", example = "1")
    private Integer idCategoriaProd;

    @Schema(description = "Nombre descriptivo de la categoría de producto", example = "Instrumentos de Cuerda")
    private String nombreCategoriaProd;
}
