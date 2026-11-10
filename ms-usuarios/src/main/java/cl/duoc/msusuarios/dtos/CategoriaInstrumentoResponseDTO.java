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

    private Integer idCategoriaInst;
    private String nombreCategoriaInst;
}