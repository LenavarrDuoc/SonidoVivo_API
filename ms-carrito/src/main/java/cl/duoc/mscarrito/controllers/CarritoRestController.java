package cl.duoc.mscarrito.controllers;

import cl.duoc.mscarrito.dto.CarritoDTO;
import cl.duoc.mscarrito.models.Carrito;
import cl.duoc.mscarrito.models.CarritoDetalle;
import cl.duoc.mscarrito.services.CarritoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j //Anotación para logs. Lombok automatiza la importación de logs y su instanciación.
@RestController
@RequestMapping("/api/v1/carritos")
@RequiredArgsConstructor
public class CarritoRestController {

    private final CarritoService carritoService;

    @GetMapping
    public ResponseEntity<List<CarritoDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todos los carritos.");
        return ResponseEntity.ok(carritoService.obtenerTodosDTO());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CarritoDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener el carrito con ID: {}", id);
        CarritoDTO dto = carritoService.obtenerPorIdDTO(id);
        if (dto == null) {
            log.info("Carrito con ID: {} no encontrado.", id);
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/by-usuario/{idUsuario}")
    public ResponseEntity<CarritoDTO> obtenerPorIdUsuario(@PathVariable Integer idUsuario) {
        log.info("Recibiendo solicitud para obtener el carrito del usuario con ID: {}", idUsuario);
        CarritoDTO dto = carritoService.obtenerPorIdUsuarioDTO(idUsuario);
        if (dto == null) {
            log.info("Carrito para el usuario con ID: {} no encontrado.", idUsuario);
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @PostMapping//Devuelve DTO en vez de entidad directa.
    public ResponseEntity<CarritoDTO> crear(@Valid @RequestBody Carrito carrito) {
        log.info("Recibiendo solicitud para crear un nuevo carrito para el usuario ID: {}", carrito.getIdUsuario());
        Carrito nuevoCarrito = carritoService.guardar(carrito);
        log.info("Carrito creado exitosamente con ID: {}", nuevoCarrito.getIdCarrito());
        return ResponseEntity.status(HttpStatus.CREATED).body(carritoService.obtenerPorIdDTO(nuevoCarrito.getIdCarrito()));
    }

    // NUEVO: Endpoint granular para agregar un producto al carrito
    @PostMapping("/{idCarrito}/items")
    public ResponseEntity<CarritoDTO> agregarItem(@PathVariable Integer idCarrito, @Valid @RequestBody CarritoDetalle detalle) {
        log.info("Recibiendo solicitud para agregar el producto ID: {} al carrito ID: {}", detalle.getIdProducto(), idCarrito);
        carritoService.agregarItem(idCarrito, detalle);
        log.info("Producto ID: {} agregado exitosamente al carrito ID: {}", detalle.getIdProducto(), idCarrito);
        return ResponseEntity.ok(carritoService.obtenerPorIdDTO(idCarrito));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Carrito> actualizar(@PathVariable Integer id, @Valid @RequestBody Carrito carrito) {
        log.info("Recibiendo solicitud para actualizar el carrito con ID: {}", id);
        return carritoService.actualizar(id, carrito)
                .map(actualizado -> {
                    log.info("Carrito con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.info("No se pudo actualizar. Carrito con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    // NUEVO: Endpoint granular para modificar cantidad
    @PutMapping("/{idCarrito}/items/{idProducto}")
    public ResponseEntity<CarritoDTO> actualizarCantidad(
            @PathVariable Integer idCarrito,
            @PathVariable Integer idProducto,
            @RequestParam Integer cantidad) {
        log.info("Recibiendo solicitud para actualizar la cantidad a {} del producto ID: {} en el carrito ID: {}", cantidad, idProducto, idCarrito);
        carritoService.actualizarCantidad(idCarrito, idProducto, cantidad);
        log.info("Cantidad actualizada exitosamente en el carrito ID: {}", idCarrito);
        return ResponseEntity.ok(carritoService.obtenerPorIdDTO(idCarrito));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el carrito con ID: {}", id);
        if (carritoService.eliminar(id)) {
            log.info("Carrito con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.info("No se pudo eliminar. Carrito con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }

    // NUEVO: Endpoint granular para eliminar un ítem específico
    @DeleteMapping("/{idCarrito}/items/{idProducto}")
    public ResponseEntity<CarritoDTO> eliminarItem(
            @PathVariable Integer idCarrito,
            @PathVariable Integer idProducto) {
        log.info("Recibiendo solicitud para eliminar el producto ID: {} del carrito ID: {}", idProducto, idCarrito);
        carritoService.eliminarItem(idCarrito, idProducto);
        log.info("Producto ID: {} eliminado exitosamente del carrito ID: {}", idProducto, idCarrito);
        return ResponseEntity.ok(carritoService.obtenerPorIdDTO(idCarrito));
    }
}