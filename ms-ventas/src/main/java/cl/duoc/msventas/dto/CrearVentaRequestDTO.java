package cl.duoc.msventas.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CrearVentaRequestDTO {

    @NotNull(message = "El ID del usuario es obligatorio")
    private Integer idUsuario;

    @NotEmpty(message = "La venta debe contener al menos un producto")
    @Valid // Le dice a Spring que también valide los objetos dentro de la lista
    private List<CrearVentaDetalleRequestDTO> items;
}