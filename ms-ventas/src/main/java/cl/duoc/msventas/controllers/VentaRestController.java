package cl.duoc.msventas.controllers;

import cl.duoc.msventas.dto.VentaRequestDTO;
import cl.duoc.msventas.dto.VentaResponseDTO;
import cl.duoc.msventas.dto.VentaUpdateDTO;
import cl.duoc.msventas.services.VentaService;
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
public class VentaRestController {

    private final VentaService ventaService;

    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todas las ventas.");
        return ResponseEntity.ok(ventaService.obtenerTodosDTO());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener la venta con ID: {}", id);
        return ventaService.obtenerPorIdDTO(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Venta con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/codigo/{codigoSeguimiento}")
    public ResponseEntity<VentaResponseDTO> obtenerPorCodigoSeguimiento(@PathVariable String codigoSeguimiento) {
        log.info("Recibiendo solicitud para obtener la venta con código de seguimiento: {}", codigoSeguimiento);
        return ventaService.obtenerPorCodigoSeguimientoDTO(codigoSeguimiento)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Venta con código de seguimiento: {} no encontrada.", codigoSeguimiento);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<VentaResponseDTO>> listarPorUsuario(@PathVariable Integer idUsuario) {
        log.info("Recibiendo solicitud para listar las ventas del usuario ID: {}", idUsuario);
        return ResponseEntity.ok(ventaService.obtenerPorIdUsuarioDTO(idUsuario));
    }

    @PostMapping
    public ResponseEntity<VentaResponseDTO> crear(@Valid @RequestBody VentaRequestDTO request) {
        log.info("Recibiendo solicitud POST para crear una nueva venta (Usuario ID: {})", request.getIdUsuario());

        VentaResponseDTO nuevaVenta = ventaService.crearVenta(request);
        log.info("Venta creada exitosamente con ID: {} y código: {}", nuevaVenta.getIdVenta(), nuevaVenta.getCodigoSeguimiento());

        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaVenta);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<VentaResponseDTO> actualizarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody VentaUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud PATCH para actualizar el estado de la venta ID: {} a '{}'", id, updateDTO.getEstadoEnvio());

        VentaResponseDTO ventaActualizada = ventaService.actualizarEstado(id, updateDTO);
        log.info("Estado de la venta ID: {} actualizado exitosamente.", id);

        return ResponseEntity.ok(ventaActualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (ventaService.eliminar(id)) {
            log.info("Venta ID: {} eliminada exitosamente", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("Intento de eliminar Venta ID: {} fallido - No existe", id);
        return ResponseEntity.notFound().build();
    }
}