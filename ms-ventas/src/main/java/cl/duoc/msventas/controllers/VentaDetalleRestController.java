package cl.duoc.msventas.controllers;

import cl.duoc.msventas.models.VentaDetalle;
import cl.duoc.msventas.services.VentaDetalleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/venta-detalles")
@RequiredArgsConstructor
public class VentaDetalleRestController {

    private final VentaDetalleService ventaDetalleService;

    @GetMapping
    public ResponseEntity<List<VentaDetalle>> listarTodos() {
        log.info("Recibiendo solicitud para listar todos los detalles de venta.");
        List<VentaDetalle> detalles = ventaDetalleService.obtenerTodos();
        log.info("Se encontraron {} detalles de venta.", detalles.size());
        return ResponseEntity.ok(detalles);
    }

    @GetMapping("/venta/{idVenta}")
    public ResponseEntity<List<VentaDetalle>> listarPorVenta(@PathVariable Integer idVenta) {
        log.info("Recibiendo solicitud para listar detalles de venta para la venta con ID: {}", idVenta);
        List<VentaDetalle> detalles = ventaDetalleService.obtenerPorVentaId(idVenta);
        log.info("Se encontraron {} detalles para la venta con ID: {}", detalles.size(), idVenta);
        return ResponseEntity.ok(detalles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaDetalle> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener el detalle de venta con ID: {}", id);
        return ventaDetalleService.obtenerPorId(id)
                .map(detalle -> {
                    log.info("Detalle de venta con ID: {} encontrado exitosamente.", id);
                    return ResponseEntity.ok(detalle);
                })
                .orElseGet(() -> {
                    log.warn("Detalle de venta con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<VentaDetalle> crear(@Valid @RequestBody VentaDetalle detalle) {
        log.info("Recibiendo solicitud para crear un nuevo detalle de venta.");
        VentaDetalle nuevoDetalle = ventaDetalleService.guardar(detalle);
        log.info("Detalle de venta creado exitosamente con ID: {}", nuevoDetalle.getIdDetalle());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoDetalle);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VentaDetalle> actualizar(@PathVariable Integer id, @Valid @RequestBody VentaDetalle detalle) {
        log.info("Recibiendo solicitud para actualizar el detalle de venta con ID: {}", id);
        return ventaDetalleService.actualizar(id, detalle)
                .map(actualizado -> {
                    log.info("Detalle de venta con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Detalle de venta con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el detalle de venta con ID: {}", id);
        if (ventaDetalleService.eliminar(id)) {
            log.info("Detalle de venta con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Detalle de venta con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }
}