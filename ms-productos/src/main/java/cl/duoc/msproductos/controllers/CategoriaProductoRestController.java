package cl.duoc.msproductos.controllers;

import cl.duoc.msproductos.dto.CategoriaProductoInputDTO;
import cl.duoc.msproductos.dto.CategoriaProductoResponseDTO;
import cl.duoc.msproductos.dto.CategoriaProductoUpdateDTO;
import cl.duoc.msproductos.services.CategoriaProductoService;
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
@RequestMapping("/api/v1/categorias-productos")
@RequiredArgsConstructor
@Tag(name = "Categorías de Productos", description = "Endpoints para la gestión de categorías del catálogo de productos")
public class CategoriaProductoRestController {

    private final CategoriaProductoService categoriaProductoService;

    @Operation(
            summary = "Listar todas las categorías de productos",
            description = "Retorna el listado completo de categorías de productos registradas en el catálogo."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de categorías obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CategoriaProductoResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<CategoriaProductoResponseDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todas las categorías de productos.");
        List<CategoriaProductoResponseDTO> categorias = categoriaProductoService.obtenerTodos();
        log.info("Se encontraron {} categorías de productos.", categorias.size());
        return ResponseEntity.ok(categorias);
    }

    @Operation(
            summary = "Obtener categoría de producto por ID",
            description = "Retorna los detalles de una categoría de producto específica a partir de su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría encontrada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Categoría de producto no encontrada con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<CategoriaProductoResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único (ID) de la categoría de producto", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Petición recibida para consultar categoría con ID: {}", id);
        return categoriaProductoService.obtenerPorId(id)
                .map(categoria -> {
                    log.info("Categoría de producto con ID: {} encontrada exitosamente.", id);
                    return ResponseEntity.ok(categoria);
                })
                .orElseGet(() -> {
                    log.warn("Categoría de producto con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Crear una nueva categoría de producto",
            description = "Registra una nueva categoría de producto en la base de datos."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Categoría creada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping
    public ResponseEntity<CategoriaProductoResponseDTO> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos para registrar la nueva categoría",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CategoriaProductoInputDTO.class))
            )
            @Valid @RequestBody CategoriaProductoInputDTO inputDTO) {
        log.info("Petición recibida para crear una nueva categoría");
        CategoriaProductoResponseDTO nuevaCategoria = categoriaProductoService.guardar(inputDTO);
        log.info("Categoría de producto creada exitosamente con ID: {}", nuevaCategoria.getIdCategoriaProd());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @Operation(
            summary = "Actualizar una categoría de producto",
            description = "Actualiza el nombre de una categoría de producto existente identificada por su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Categoría de producto actualizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CategoriaProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de actualización inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Categoría de producto no encontrada con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<CategoriaProductoResponseDTO> actualizar(
            @Parameter(description = "Identificador único (ID) de la categoría a actualizar", required = true, example = "1")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nuevos datos de la categoría",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CategoriaProductoUpdateDTO.class))
            )
            @Valid @RequestBody CategoriaProductoUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud para actualizar la categoría de producto con ID: {}", id);
        return categoriaProductoService.actualizar(id, updateDTO)
                .map(actualizada -> {
                    log.info("Categoría de producto con ID: {} actualizada exitosamente.", id);
                    return ResponseEntity.ok(actualizada);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Categoría de producto con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Eliminar una categoría de producto",
            description = "Elimina permanentemente una categoría de producto del sistema mediante su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Categoría de producto eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Categoría de producto no encontrada con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único (ID) de la categoría a eliminar", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar la categoría de producto con ID: {}", id);
        if (categoriaProductoService.eliminar(id)) {
            log.info("Categoría de producto con ID: {} eliminada exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Categoría de producto con ID: {} no encontrada.", id);
        return ResponseEntity.notFound().build();
    }
}
