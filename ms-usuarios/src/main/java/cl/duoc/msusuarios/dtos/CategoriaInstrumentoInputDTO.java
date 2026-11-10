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
@Schema(name = "CategoriaInstrumentoInputDTO", description = "Payload para la creación de una nueva categoría de instrumento")
public class CategoriaInstrumentoInputDTO {

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    @Size(min = 3, max = 100, message = "El nombre de la categoría debe tener entre 3 y 100 caracteres")
    @Schema(description = "Nombre de la categoría de instrumento", example = "Cuerdas")
    private String nombreCategoriaInst;
}