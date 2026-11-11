package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.CategoriaInstrumentoInputDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoResponseDTO;
import cl.duoc.msusuarios.dtos.CategoriaInstrumentoUpdateDTO;
import cl.duoc.msusuarios.services.CategoriaInstrumentoService;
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
@RequestMapping("/api/v1/categorias-instrumentos")
@RequiredArgsConstructor
@Tag(name = "Categorías de Instrumentos", description = "Endpoints para la gestión de categorías de instrumentos musicales")
public class CategoriaInstrumentoRestController {

    private final CategoriaInstrumentoService categoriaInstrumentoService;

    // Este endpoint debe ser consumido por el FrontEnd al cargar la lista de categorías de instrumentos en "Formulario de Registro".
    @Operation(
            summary = "Listar todas las categorías de instrumentos",
            description = "Retorna el listado completo de categorías de instrumentos musicales disponibles."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de categorías de instrumentos recuperada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CategoriaInstrumentoResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<CategoriaInstrumentoResponseDTO>> listarTodos() {
        log.info("Petición REST recibida para listar todas las categorías de instrumentos");
        List<CategoriaInstrumentoResponseDTO> categorias = categoriaInstrumentoService.obtenerTodos();
        log.info("Se encontraron {} categorías de instrumentos.", categorias.size());
        return ResponseEntity.ok(categorias);
    }

    @Operation(
            summary = "Obtener categoría de instrumento por ID",
            description = "Retorna los detalles de una categoría de instrumento específica a partir de su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría de instrumento encontrada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaInstrumentoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Categoría de instrumento no encontrada con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaInstrumentoResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único (ID) de la categoría de instrumento", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Petición REST recibida para consultar categoría de instrumento con ID: {}", id);
        return categoriaInstrumentoService.obtenerPorId(id)
                .map(categoriaDto -> {
                    log.info("Categoría de instrumento con ID: {} encontrada exitosamente.", id);
                    return ResponseEntity.ok(categoriaDto);
                })
                .orElseGet(() -> {
                    log.warn("Consulta fallida: Categoría de instrumento con ID: {} no encontrada", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Crear una nueva categoría de instrumento",
            description = "Registra una nueva categoría de instrumento en la base de datos."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Categoría de instrumento creada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaInstrumentoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: Ya existe una categoría con ese nombre", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping
    public ResponseEntity<CategoriaInstrumentoResponseDTO> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos para registrar la nueva categoría de instrumento",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CategoriaInstrumentoInputDTO.class))
            )
            @Valid @RequestBody CategoriaInstrumentoInputDTO inputDTO) {
        log.info("Petición REST recibida para crear una nueva categoría de instrumento");
        CategoriaInstrumentoResponseDTO nuevaCategoria = categoriaInstrumentoService.guardar(inputDTO);
        log.info("Categoría de instrumento creada exitosamente con ID: {}", nuevaCategoria.getIdCategoriaInst());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @Operation(
            summary = "Actualizar una categoría de instrumento",
            description = "Actualiza los datos de una categoría de instrumento existente identificada por su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría de instrumento actualizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaInstrumentoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de actualización inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Categoría de instrumento no encontrada con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto: El nombre de la categoría de instrumento ya existe", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaInstrumentoResponseDTO> actualizar(
            @Parameter(description = "Identificador único (ID) de la categoría de instrumento a actualizar", required = true, example = "1")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nuevos datos de la categoría de instrumento",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CategoriaInstrumentoUpdateDTO.class))
            )
            @Valid @RequestBody CategoriaInstrumentoUpdateDTO updateDTO) {
        log.info("Petición REST recibida para actualizar categoría de instrumento con ID: {}", id);
        return categoriaInstrumentoService.actualizar(id, updateDTO)
                .map(categoriaDto -> {
                    log.info("Categoría de instrumento con ID: {} actualizada exitosamente.", id);
                    return ResponseEntity.ok(categoriaDto);
                })
                .orElseGet(() -> {
                    log.warn("Actualización fallida: Categoría de instrumento con ID: {} no encontrada", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Eliminar una categoría de instrumento",
            description = "Elimina permanentemente una categoría de instrumento del sistema según su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoría de instrumento eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Categoría de instrumento no encontrada con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único (ID) de la categoría de instrumento a eliminar", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar la categoría de instrumento con ID: {}", id);
        if (categoriaInstrumentoService.eliminar(id)) {
            log.info("Categoría de instrumento con ID: {} eliminada exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Categoría de instrumento con ID: {} no encontrada.", id);
        return ResponseEntity.notFound().build();
    }
}
