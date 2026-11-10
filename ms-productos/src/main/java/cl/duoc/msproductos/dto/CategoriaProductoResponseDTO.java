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
@Schema(name = "CategoriaProductoResponseDTO", description = "Respuesta con los datos de la categoría")
public class CategoriaProductoResponseDTO {

    private Integer idCategoriaProd;
    private String nombreCategoriaProd;
}