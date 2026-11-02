package cl.duoc.msventas.controllers;

import cl.duoc.msventas.models.VentaDetalle;
import cl.duoc.msventas.services.VentaDetalleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/venta-detalles")
@RequiredArgsConstructor
public class VentaDetalleRestController {

    private final VentaDetalleService ventaDetalleService;

    @GetMapping
    public ResponseEntity<List<VentaDetalle>> listarTodos() {
        return ResponseEntity.ok(ventaDetalleService.obtenerTodos());
    }

    @GetMapping("/venta/{idVenta}")
    public ResponseEntity<List<VentaDetalle>> listarPorVenta(@PathVariable Integer idVenta) {
        return ResponseEntity.ok(ventaDetalleService.obtenerPorVentaId(idVenta));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaDetalle> obtenerPorId(@PathVariable Integer id) {
        return ventaDetalleService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<VentaDetalle> crear(@RequestBody VentaDetalle detalle) {
        VentaDetalle nuevoDetalle = ventaDetalleService.guardar(detalle);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoDetalle);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VentaDetalle> actualizar(@PathVariable Integer id, @RequestBody VentaDetalle detalle) {
        return ventaDetalleService.actualizar(id, detalle)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (ventaDetalleService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}