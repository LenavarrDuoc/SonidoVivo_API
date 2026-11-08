package cl.duoc.msventas.controllers;

import cl.duoc.msventas.dto.CrearVentaRequestDTO;
import cl.duoc.msventas.dto.VentaDTO;
import cl.duoc.msventas.models.Venta;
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
    public ResponseEntity<List<VentaDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todas las ventas.");
        return ResponseEntity.ok(ventaService.obtenerTodosDTO());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener la venta con ID: {}", id);
        return ventaService.obtenerPorIdDTO(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Venta con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping("/codigo/{codigoSeguimiento}")
    public ResponseEntity<VentaDTO> obtenerPorCodigoSeguimiento(@PathVariable String codigoSeguimiento) {
        return ventaService.obtenerPorCodigoSeguimientoDTO(codigoSeguimiento)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<VentaDTO>> listarPorUsuario(@PathVariable Integer idUsuario) {
        return ResponseEntity.ok(ventaService.obtenerPorIdUsuarioDTO(idUsuario));
    }

    @PostMapping
    public ResponseEntity<VentaDTO> crear(@Valid @RequestBody CrearVentaRequestDTO request) {
        log.info("Recibiendo solicitud POST para crear una nueva venta (Usuario ID: {})", request.getIdUsuario());

        // El servicio crea y guarda la entidad en BD con todos los cálculos automáticos
        Venta nuevaVenta = ventaService.crearVenta(request);

        // Volvemos a consultar la venta para devolverla formateada con los Mappers
        return ventaService.obtenerPorIdDTO(nuevaVenta.getIdVenta())
                .map(dto -> ResponseEntity.status(HttpStatus.CREATED).body(dto))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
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