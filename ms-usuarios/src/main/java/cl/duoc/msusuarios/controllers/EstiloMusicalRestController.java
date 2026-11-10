package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.EstiloMusicalInputDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalResponseDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalUpdateDTO;
import cl.duoc.msusuarios.services.EstiloMusicalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/estilos-musicales")
@RequiredArgsConstructor
@Tag(name = "Estilos Musicales", description = "Endpoints para la gestión de estilos musicales")
public class EstiloMusicalRestController {

    private final EstiloMusicalService estiloMusicalService;

    // Este endpoint debe ser consumido por el FrontEnd al cargar la lista de estilos musicales en "Formulario de Registro".
    @Operation(
            summary = "Listar todos los estilos musicales",
            description = "Retorna el catálogo completo de estilos musicales disponibles para los usuarios."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de estilos musicales recuperada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = EstiloMusicalResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<EstiloMusicalResponseDTO>> listarTodos() {
        log.info("Petición REST recibida para listar todos los estilos musicales");
        List<EstiloMusicalResponseDTO> estilos = estiloMusicalService.obtenerTodos();
        log.info("Se encontraron {} estilos musicales.", estilos.size());
        return ResponseEntity.ok(estilos);
    }

    @Operation(
            summary = "Obtener estilo musical por ID",
            description = "Retorna los detalles de un estilo musical específico a partir de su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estilo musical encontrado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EstiloMusicalResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Estilo musical no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<EstiloMusicalResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único (ID) del estilo musical", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Petición REST recibida para consultar estilo musical con ID: {}", id);
        return estiloMusicalService.obtenerPorId(id)
                .map(estilo -> {
                    log.info("Estilo musical con ID: {} encontrado exitosamente.", id);
                    return ResponseEntity.ok(estilo);
                })
                .orElseGet(() -> {
                    log.warn("Estilo musical con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Crear un nuevo estilo musical",
            description = "Registra un nuevo estilo musical en el catálogo del sistema."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Estilo musical creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EstiloMusicalResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: Ya existe un estilo musical con ese nombre", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping
    public ResponseEntity<EstiloMusicalResponseDTO> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos para registrar el estilo musical",
                    required = true,
                    content = @Content(schema = @Schema(implementation = EstiloMusicalInputDTO.class))
            )
            @Valid @RequestBody EstiloMusicalInputDTO inputDTO) {
        log.info("Petición REST recibida para crear un nuevo estilo musical");
        EstiloMusicalResponseDTO nuevoEstilo = estiloMusicalService.guardar(inputDTO);
        log.info("Estilo musical creado exitosamente con ID: {}", nuevoEstilo.getIdEstilo());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEstilo);
    }

    @Operation(
            summary = "Actualizar un estilo musical",
            description = "Actualiza los datos de un estilo musical existente según su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estilo musical actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = EstiloMusicalResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de actualización inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Estilo musical no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: El nombre del estilo musical ya existe", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<EstiloMusicalResponseDTO> actualizar(
            @Parameter(description = "Identificador único (ID) del estilo musical a actualizar", required = true, example = "1")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nuevos datos del estilo musical",
                    required = true,
                    content = @Content(schema = @Schema(implementation = EstiloMusicalUpdateDTO.class))
            )
            @Valid @RequestBody EstiloMusicalUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud para actualizar el estilo musical con ID: {}", id);
        return estiloMusicalService.actualizar(id, updateDTO)
                .map(actualizado -> {
                    log.info("Estilo musical con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Estilo musical con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Eliminar un estilo musical",
            description = "Elimina permanentemente un estilo musical del catálogo mediante su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Estilo musical eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Estilo musical no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único (ID) del estilo musical a eliminar", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el estilo musical con ID: {}", id);
        if (estiloMusicalService.eliminar(id)) {
            log.info("Estilo musical con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Estilo musical con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }
}
