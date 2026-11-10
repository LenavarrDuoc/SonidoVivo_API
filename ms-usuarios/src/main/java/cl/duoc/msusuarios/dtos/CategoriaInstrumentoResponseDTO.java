package cl.duoc.msusuarios.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "CategoriaInstrumentoResponseDTO", description = "Respuesta con los datos de la categoría de instrumento")
public class CategoriaInstrumentoResponseDTO {

    @Schema(description = "Identificador único de la categoría de instrumento", example = "1")
    private Integer idCategoriaInst;

    @Schema(description = "Nombre de la categoría de instrumento", example = "Cuerdas")
    private String nombreCategoriaInst;
}
