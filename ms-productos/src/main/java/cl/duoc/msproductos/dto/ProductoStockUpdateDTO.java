package cl.duoc.msproductos.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Schema(description = "Objeto de transferencia para la actualización parcial del stock de un producto")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoStockUpdateDTO {

    @Schema(description = "Cantidad a ajustar en el stock actual (usa valores negativos para descontar y positivos para restituir)", example = "5")
    @NotNull(message = "La cantidad a ajustar es obligatoria")
    private Integer cantidadAjuste;

}
