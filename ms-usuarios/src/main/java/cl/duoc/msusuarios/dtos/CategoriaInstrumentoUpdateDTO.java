package cl.duoc.msusuarios.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "CategoriaInstrumentoUpdateDTO", description = "Payload para la actualización de una categoría de instrumento existente")
public class CategoriaInstrumentoUpdateDTO {

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre de la categoría debe tener entre 3 y 100 caracteres")
    @Schema(description = "Nuevo nombre de la categoría de instrumento", example = "Viento y Cuerdas")
    private String nombreCategoriaInst;
}
