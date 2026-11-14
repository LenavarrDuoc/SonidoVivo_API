package cl.duoc.mscarrito.controllers;

import cl.duoc.mscarrito.dto.CarritoDetalleInputDTO;
import cl.duoc.mscarrito.dto.CarritoInputDTO;
import cl.duoc.mscarrito.dto.CarritoResponseDTO;
import cl.duoc.mscarrito.services.CarritoService;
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

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j // Anotación para logs. Lombok automatiza la importación de logs y su instanciación.
@RestController
@RequestMapping("/api/v1/carritos")
@RequiredArgsConstructor
@Tag(name = "Carritos", description = "Endpoints para la gestión del carrito de compras y sus ítems")
public class CarritoRestController {

    private final CarritoService carritoService;

    @Operation(
            summary = "Listar todos los carritos",
            description = "Retorna el listado completo de todos los carritos registrados en el sistema con sus respectivos cálculos e ítems."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de carritos obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = CarritoResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<CarritoResponseDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todos los carritos.");
        return ResponseEntity.ok(carritoService.obtenerTodosDTO());
    }

    @Operation(
            summary = "Obtener carrito por ID",
            description = "Retorna el carrito de compras correspondiente al identificador único especificado."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Carrito encontrado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CarritoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<CarritoResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único (ID) del carrito", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener el carrito con ID: {}", id);
        CarritoResponseDTO dto = carritoService.obtenerPorIdDTO(id);
        if (dto == null) {
            log.info("Carrito con ID: {} no encontrado.", id);
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @Operation(
            summary = "Obtener carrito por ID de usuario",
            description = "Retorna el carrito de compras activo asociado a un usuario específico."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Carrito del usuario encontrado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CarritoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado para el usuario especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/by-usuario/{idUsuario}")
    public ResponseEntity<CarritoResponseDTO> obtenerPorIdUsuario(
            @Parameter(description = "Identificador único (ID) del usuario", required = true, example = "1")
            @PathVariable Integer idUsuario) {
        log.info("Recibiendo solicitud para obtener el carrito del usuario con ID: {}", idUsuario);
        CarritoResponseDTO dto = carritoService.obtenerPorIdUsuarioDTO(idUsuario);
        if (dto == null) {
            log.info("Carrito para el usuario con ID: {} no encontrado.", idUsuario);
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @Operation(
            summary = "Crear u obtener carrito de usuario",
            description = "Crea un nuevo carrito de compras para el usuario o retorna el carrito ya existente si ya posee uno activo."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Carrito obtenido o creado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CarritoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping // Devuelve DTO en vez de entidad directa
    public ResponseEntity<CarritoResponseDTO> crear(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos para inicializar el carrito del usuario",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CarritoInputDTO.class))
            )
            @Valid @RequestBody CarritoInputDTO inputDTO) {
        log.info("Recibiendo solicitud para crear un nuevo carrito para el usuario ID: {}", inputDTO.getIdUsuario());
        CarritoResponseDTO nuevoCarrito = carritoService.guardar(inputDTO);
        log.info("Carrito creado exitosamente con ID: {}", nuevoCarrito.getIdCarrito());
        return ResponseEntity.status(HttpStatus.OK).body(nuevoCarrito); //devuelve siempre un 200 ya que crea o devuelve un carrito ya existente. Carrito siempre listo.
    }

    // Endpoint granular para agregar un producto al carrito
    @Operation(
            summary = "Agregar producto al carrito",
            description = "Agrega una cantidad determinada de un producto específico al carrito de compras. Si ya existía en el carrito, se suma la cantidad."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Producto agregado exitosamente al carrito",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CarritoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de ítem inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Carrito o producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping("/{idCarrito}/items")
    public ResponseEntity<CarritoResponseDTO> agregarItem(
            @Parameter(description = "Identificador único (ID) del carrito", required = true, example = "1")
            @PathVariable Integer idCarrito,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del producto y cantidad a agregar al carrito",
                    required = true,
                    content = @Content(schema = @Schema(implementation = CarritoDetalleInputDTO.class))
            )
            @Valid @RequestBody CarritoDetalleInputDTO itemDTO) {
        log.info("Recibiendo solicitud para agregar el producto ID: {} al carrito ID: {}", itemDTO.getIdProducto(), idCarrito);
        carritoService.agregarItem(idCarrito, itemDTO);
        log.info("Producto ID: {} agregado exitosamente al carrito ID: {}", itemDTO.getIdProducto(), idCarrito);
        return ResponseEntity.ok(carritoService.obtenerPorIdDTO(idCarrito));
    }

    // Endpoint granular para modificar cantidad
    @Operation(
            summary = "Actualizar cantidad de un producto en el carrito",
            description = "Modifica la cantidad de unidades seleccionadas para un producto específico dentro del carrito."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Cantidad actualizada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CarritoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Cantidad inválida", content = @Content),
            @ApiResponse(responseCode = "404", description = "Carrito o producto no encontrado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PutMapping("/{idCarrito}/items/{idProducto}")
    public ResponseEntity<CarritoResponseDTO> actualizarCantidad(
            @Parameter(description = "Identificador único (ID) del carrito", required = true, example = "1")
            @PathVariable Integer idCarrito,
            @Parameter(description = "Identificador único (ID) del producto", required = true, example = "1")
            @PathVariable Integer idProducto,
            @Parameter(description = "Nueva cantidad de unidades del producto (mínimo 1)", required = true, example = "3")
            @RequestParam Integer cantidad) {
        log.info("Recibiendo solicitud para actualizar la cantidad a {} del producto ID: {} en el carrito ID: {}", cantidad, idProducto, idCarrito);
        carritoService.actualizarCantidad(idCarrito, idProducto, cantidad);
        log.info("Cantidad actualizada exitosamente en el carrito ID: {}", idCarrito);
        return ResponseEntity.ok(carritoService.obtenerPorIdDTO(idCarrito));
    }

    @Operation(
            summary = "Eliminar un carrito",
            description = "Elimina permanentemente un carrito de compras y todos sus ítems asociados mediante su ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Carrito eliminado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Carrito no encontrado con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único (ID) del carrito a eliminar", required = true, example = "1")
            @PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el carrito con ID: {}", id);
        if (carritoService.eliminar(id)) {
            log.info("Carrito con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.info("No se pudo eliminar. Carrito con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }

    // Endpoint granular para eliminar un ítem específico
    @Operation(
            summary = "Eliminar un producto específico del carrito",
            description = "Remueve un producto del carrito de compras y recalcula automáticamente los totales."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Ítem eliminado exitosamente del carrito",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = CarritoResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Carrito o producto no encontrado en el carrito", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{idCarrito}/items/{idProducto}")
    public ResponseEntity<CarritoResponseDTO> eliminarItem(
            @Parameter(description = "Identificador único (ID) del carrito", required = true, example = "1")
            @PathVariable Integer idCarrito,
            @Parameter(description = "Identificador único (ID) del producto a remover", required = true, example = "1")
            @PathVariable Integer idProducto) {
        log.info("Recibiendo solicitud para eliminar el producto ID: {} del carrito ID: {}", idProducto, idCarrito);
        carritoService.eliminarItem(idCarrito, idProducto);
        log.info("Producto ID: {} eliminado exitosamente del carrito ID: {}", idProducto, idCarrito);
        return ResponseEntity.ok(carritoService.obtenerPorIdDTO(idCarrito));
    }

    @Operation(
            summary = "Vaciar carrito por usuario",
            description = "Elimina todos los productos del carrito de un usuario específico manteniendo la cabecera del carrito. Ideal para limpieza post-compra."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Carrito vaciado exitosamente"),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/usuario/{idUsuario}/vaciar")
    public ResponseEntity<Void> vaciarCarrito(
            @Parameter(description = "ID del usuario dueño del carrito", required = true, example = "1")
            @PathVariable Integer idUsuario) {

        log.info("Recibiendo solicitud para vaciar el carrito del usuario ID: {}", idUsuario);
        carritoService.vaciarCarritoPorUsuario(idUsuario);
        return ResponseEntity.noContent().build();
    }
}
