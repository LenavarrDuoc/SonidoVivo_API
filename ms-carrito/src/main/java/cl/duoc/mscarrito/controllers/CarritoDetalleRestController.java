package cl.duoc.mscarrito.controllers;

import cl.duoc.mscarrito.models.CarritoDetalle;
import cl.duoc.mscarrito.services.CarritoDetalleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/carrito-detalles")
@RequiredArgsConstructor
public class CarritoDetalleRestController {

    private final CarritoDetalleService carritoDetalleService;

    @GetMapping
    public ResponseEntity<List<CarritoDetalle>> listarTodos() {
        return ResponseEntity.ok(carritoDetalleService.obtenerTodos());
    }

    @GetMapping("/carrito/{idCarrito}")
    public ResponseEntity<List<CarritoDetalle>> listarPorCarrito(@PathVariable Integer idCarrito) {
        return ResponseEntity.ok(carritoDetalleService.obtenerPorCarritoId(idCarrito));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarritoDetalle> obtenerPorId(@PathVariable Integer id) {
        return carritoDetalleService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CarritoDetalle> crear(@RequestBody CarritoDetalle detalle) {
        CarritoDetalle nuevoDetalle = carritoDetalleService.guardar(detalle);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoDetalle);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CarritoDetalle> actualizar(@PathVariable Integer id, @RequestBody CarritoDetalle detalle) {
        return carritoDetalleService.actualizar(id, detalle)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (carritoDetalleService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}