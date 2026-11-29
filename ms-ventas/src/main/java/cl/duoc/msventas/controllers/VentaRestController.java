package cl.duoc.msventas.controllers;

import cl.duoc.msventas.dto.VentaRequestDTO;
import cl.duoc.msventas.dto.VentaResponseDTO;
import cl.duoc.msventas.dto.VentaUpdateDTO;
import cl.duoc.msventas.services.VentaService;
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
@RequestMapping("/api/v1/ventas")
@RequiredArgsConstructor
@Tag(name = "Ventas", description = "Endpoints para la gestión, consulta, creación y actualización logística de ventas")
public class VentaRestController {

    private final VentaService ventaService;

    @Operation(
            summary = "Listar todas las ventas",
            description = "Retorna el listado completo de todas las ventas registradas con sus montos, detalles y datos de usuarios y productos asociados."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de ventas obtenida exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = VentaResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todas las ventas.");
        return ResponseEntity.ok(ventaService.obtenerTodosDTO());
    }

    @Operation(
            summary = "Obtener venta por ID",
            description = "Retorna la información completa de una venta específica según su identificador numérico único."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Venta encontrada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = VentaResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada con el ID especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/{idVenta}")
    public ResponseEntity<VentaResponseDTO> obtenerPorId(
            @Parameter(description = "Identificador único de la venta", required = true, example = "1")
            @PathVariable Integer idVenta) {
        log.info("Recibiendo solicitud para obtener la venta con ID: {}", idVenta);
        return ventaService.obtenerPorIdDTO(idVenta)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Venta con ID: {} no encontrada.", idVenta);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Obtener venta por código de seguimiento",
            description = "Permite a los usuarios y al personal de logística rastrear una venta mediante su código de seguimiento alfanumérico único."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Venta encontrada exitosamente con el código indicado",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = VentaResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada con el código de seguimiento especificado", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/codigo/{codigoSeguimiento}")
    public ResponseEntity<VentaResponseDTO> obtenerPorCodigoSeguimiento(
            @Parameter(description = "Código alfanumérico único de seguimiento del pedido", required = true, example = "VTA-7E8B1C4A")
            @PathVariable String codigoSeguimiento) {
        log.info("Recibiendo solicitud para obtener la venta con código de seguimiento: {}", codigoSeguimiento);
        return ventaService.obtenerPorCodigoSeguimientoDTO(codigoSeguimiento)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Venta con código de seguimiento: {} no encontrada.", codigoSeguimiento);
                    return ResponseEntity.notFound().build();
                });
    }

    @Operation(
            summary = "Listar ventas por ID de usuario",
            description = "Retorna el historial de compras y pedidos realizados por un cliente específico."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Historial de ventas del usuario obtenido exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            array = @ArraySchema(schema = @Schema(implementation = VentaResponseDTO.class))
                    )
            ),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<VentaResponseDTO>> listarPorUsuario(
            @Parameter(description = "Identificador único del usuario", required = true, example = "3")
            @PathVariable Integer idUsuario) {
        log.info("Recibiendo solicitud para listar las ventas del usuario ID: {}", idUsuario);
        return ResponseEntity.ok(ventaService.obtenerPorIdUsuarioDTO(idUsuario));
    }

    @Operation(
            summary = "Crear venta orquestada",
            description = "Genera una nueva venta orquestando la lectura del carrito activo del usuario, descuento de inventario en ms-productos, registro de venta y vaciado de carrito."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Venta creada y procesada exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = VentaResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos", content = @Content),
            @ApiResponse(responseCode = "409", description = "Conflicto de negocio (carrito vacío o quiebre de stock)", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PostMapping
    public ResponseEntity<VentaResponseDTO> crear(@Valid @RequestBody VentaRequestDTO request) {
        log.info("Recibiendo solicitud POST para crear una nueva venta (Usuario ID: {})", request.getIdUsuario());

        VentaResponseDTO nuevaVenta = ventaService.crearVenta(request);
        log.info("Venta creada exitosamente con ID: {} y código: {}", nuevaVenta.getIdVenta(), nuevaVenta.getCodigoSeguimiento());

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaVenta);
    }

    @Operation(
            summary = "Actualizar estado logístico del envío",
            description = "Permite modificar el estado de entrega o despacho de una venta existente (Registrado, En Proceso, Enviado, Entregado)."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estado de la venta actualizado exitosamente",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = VentaResponseDTO.class)
                    )
            ),
            @ApiResponse(responseCode = "400", description = "Estado no válido o formato erróneo", content = @Content),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @PatchMapping("/{idVenta}/estado")
    public ResponseEntity<VentaResponseDTO> actualizarEstado(
            @Parameter(description = "Identificador único de la venta", required = true, example = "1")
            @PathVariable Integer idVenta,
            @Valid @RequestBody VentaUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud PATCH para actualizar el estado de la venta ID: {} a '{}'", idVenta, updateDTO.getEstadoEnvio());

        VentaResponseDTO ventaActualizada = ventaService.actualizarEstado(idVenta, updateDTO);
        log.info("Estado de la venta ID: {} actualizado exitosamente.", idVenta);

        return ResponseEntity.ok(ventaActualizada);
    }

    @Operation(
            summary = "Eliminar venta y restituir stock",
            description = "Elimina un registro de venta del sistema y restituye automáticamente el stock de los productos asociados."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Venta eliminada y stock restituido exitosamente"),
            @ApiResponse(responseCode = "404", description = "Venta no encontrada para eliminar", content = @Content),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content)
    })
    @DeleteMapping("/{idVenta}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "Identificador único de la venta a eliminar", required = true, example = "1")
            @PathVariable Integer idVenta) {
        if (ventaService.eliminar(idVenta)) {
            log.info("Venta ID: {} eliminada exitosamente", idVenta);
            return ResponseEntity.noContent().build();
        }
        log.warn("Intento de eliminar Venta ID: {} fallido - No existe", idVenta);
        return ResponseEntity.notFound().build();
    }
}
