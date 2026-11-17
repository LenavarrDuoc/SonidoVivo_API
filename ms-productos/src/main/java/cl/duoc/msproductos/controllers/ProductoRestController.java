package cl.duoc.msproductos.controllers;

import cl.duoc.msproductos.dto.ProductoInputDTO;
import cl.duoc.msproductos.dto.ProductoResponseDTO;
import cl.duoc.msproductos.dto.ProductoStockUpdateDTO;
import cl.duoc.msproductos.dto.ProductoUpdateDTO;
import cl.duoc.msproductos.services.ProductoService;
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

// Imports para la recepción de archivos multimedia desde el FrontEnd (guardado de imágenes de productos):
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Endpoints para la gestión del catálogo de productos e inventario")
public class ProductoRestController {

    private final ProductoService productoService;

    @Operation(
            summary = "Listar todos los productos",
            description = "Retorna el catálogo completo de productos registrados en el sistema, incluyendo sus características y categoría asociada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista completa de productos obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ProductoResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<ProductoResponseDTO>> listarTodos() {
        log.info("Procesando solicitud para listar todos los productos");
        List<ProductoResponseDTO> productos = productoService.obtenerTodos();
        log.info("Se encontraron {} productos.", productos.size());
        return ResponseEntity.ok(productos);
    }

    @Operation(
            summary = "Listar productos activos",
            description = "Retorna únicamente los productos que se encuentran habilitados y disponibles para la venta en el catálogo."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de productos activos obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = ProductoResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/activos")
    public ResponseEntity<List<ProductoResponseDTO>> listarActivos() {
        log.info("Procesando solicitud para listar productos activos");
        List<ProductoResponseDTO> productosActivos = productoService.obtenerActivos();
        log.info("Se encontraron {} productos activos.", productosActivos.size());
        return ResponseEntity.ok(productosActivos);
    }

    @Operation(
            summary = "Obtener producto por ID",
            description = "Retorna la información detallada de un producto específico mediante su identificador único."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto encontrado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado con el ID proporcionado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único (ID) del producto", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener el producto con ID: {}", id);
        ProductoResponseDTO productoResponseDTO = productoService.obtenerPorId(id);
        if (productoResponseDTO == null) {
            log.warn("Producto con ID: {} no encontrado.", id);
            return ResponseEntity.notFound().build();
        }
        log.info("Producto con ID: {} encontrado exitosamente.", id);
        return ResponseEntity.ok(productoResponseDTO);
    }

    @Operation(
            summary = "Crear un nuevo producto",
            description = "Registra un nuevo producto en el catálogo con sus especificaciones técnicas, precio, stock y categoría asociada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Producto creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos o campos obligatorios faltantes", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos para el registro del nuevo producto",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ProductoInputDTO.class))
            )
            @Valid @RequestBody ProductoInputDTO inputDTO) {
        // Registramos solo metadatos inofensivos (como la categoría) para trazabilidad, nunca nombres, descripciones o datos sensibles.
        log.info("Recibiendo solicitud para crear un nuevo producto: {}", inputDTO.getNombre());

        ProductoResponseDTO nuevoProducto = productoService.guardar(inputDTO);

        log.info("Producto creado exitosamente con ID asignado: {}", nuevoProducto.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @Operation(
            summary = "Actualizar un producto existente",
            description = "Actualiza la información, características, precio, stock o disponibilidad de un producto existente identificado por su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de actualización inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @Parameter(description = "Identificador único (ID) del producto a actualizar", required = true, example = "1")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Nuevos datos del producto a actualizar",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ProductoUpdateDTO.class))
            )
            @Valid @RequestBody ProductoUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud para actualizar el producto con ID: {}", id);
        return productoService.actualizar(id, updateDTO)
                .map(actualizado -> {
                    log.info("Producto con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Producto con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // Nuevo endpoint dedicado para recibir y, luego, subir o reemplazar la imagen de un producto en MinIO.
    @Operation(
            summary = "Subir o actualizar la imagen de un producto",
            description = "Recibe un archivo de imagen en formato multipart/form-data, lo almacena en el servidor de objetos (MinIO) y actualiza la URI de la imagen del producto asociado al ID."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Imagen subida y asociada al producto exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Archivo de imagen inválido, nulo o vacío", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno al procesar o almacenar la imagen", content = @Content)
    })
    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductoResponseDTO> subirImagen(
            @Parameter(description = "Identificador único (ID) del producto al cual se asociará la imagen", required = true, example = "1")
            @PathVariable Integer id,
            @Parameter(description = "Archivo físico de imagen (JPG, PNG, WEBP, etc.)", required = true)
            @RequestPart("file") MultipartFile file) {

        log.info("Recibiendo solicitud POST multipart para subir imagen del producto con ID: {}", id);

        try {
            return productoService.subirImagen(id, file)
                    .map(actualizado -> {
                        log.info("Imagen asociada exitosamente al producto con ID: {}", id);
                        return ResponseEntity.ok(actualizado);
                    })
                    .orElseGet(() -> {
                        log.warn("No se pudo asociar la imagen. Producto con ID: {} no encontrado.", id);
                        return ResponseEntity.notFound().build();
                    });
        } catch (IllegalArgumentException e) {
            log.warn("Solicitud de subida de imagen rechazada para producto ID: {}. Motivo: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }


    //Nuevo endpoint para solo consumir al modificar stock de productos (disminuir o aumentar) tanto para ms-ventas como administrador desde panel de administración.
    @Operation(
            summary = "Ajustar stock de un producto",
            description = "Aumenta o disminuye el inventario actual de un producto mediante un valor de ajuste (positivo o negativo)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Stock del producto actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ProductoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de ajuste inválidos o stock resultante negativo", content = @Content),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductoResponseDTO> ajustarStock(
            @Parameter(description = "Identificador único (ID) del producto a ajustar", required = true, example = "1")
            @PathVariable Integer id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Valor a sumar o restar del stock actual",
                    required = true,
                    content = @Content(schema = @Schema(implementation = ProductoStockUpdateDTO.class))
            )
            @Valid @RequestBody ProductoStockUpdateDTO ajusteDTO) {

        log.info("Recibiendo solicitud PATCH para ajustar stock del producto ID: {}. Cantidad de ajuste: {}", id, ajusteDTO.getCantidadAjuste());

        try {
            return productoService.ajustarStock(id, ajusteDTO.getCantidadAjuste())
                    .map(actualizado -> {
                        log.info("Stock del producto ID: {} modificado exitosamente por endpoint PATCH.", id);
                        return ResponseEntity.ok(actualizado);
                    })
                    .orElseGet(() -> {
                        log.warn("No se pudo ajustar stock por endpoint PATCH. Producto ID: {} no encontrado.", id);
                        return ResponseEntity.notFound().build();
                    });
        } catch (IllegalArgumentException e) {
            log.warn("Operación de ajuste de stock rechazada para producto ID: {}. Motivo: {}", id, e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }


    @Operation(
            summary = "Eliminar un producto",
            description = "Elimina permanentemente un producto del catálogo del sistema mediante su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Producto eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Producto no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único (ID) del producto a eliminar", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el producto con ID: {}", id);
        if (productoService.eliminar(id)) {
            log.info("Producto con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Producto con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }
}
