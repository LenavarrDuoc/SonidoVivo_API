package cl.duoc.msproductos.controllers;

import cl.duoc.msproductos.dto.ProductoDTO;
import cl.duoc.msproductos.models.Producto;
import cl.duoc.msproductos.services.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/productos")
@RequiredArgsConstructor
public class ProductoRestController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todos los productos.");
        List<ProductoDTO> productos = productoService.obtenerTodos();
        log.info("Se encontraron {} productos.", productos.size());
        return ResponseEntity.ok(productos);
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ProductoDTO>> listarActivos() {
        log.info("Recibiendo solicitud para listar los productos activos.");
        List<ProductoDTO> productosActivos = productoService.obtenerActivos();
        log.info("Se encontraron {} productos activos.", productosActivos.size());
        return ResponseEntity.ok(productosActivos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener el producto con ID: {}", id);
        ProductoDTO productoDTO = productoService.obtenerPorId(id);
        if (productoDTO == null) {
            log.warn("Producto con ID: {} no encontrado.", id);
            return ResponseEntity.notFound().build();
        }
        log.info("Producto con ID: {} encontrado exitosamente.", id);
        return ResponseEntity.ok(productoDTO);
    }

    @PostMapping
    public ResponseEntity<Producto> crear(@Valid @RequestBody Producto producto) {
        log.info("Recibiendo solicitud para crear un nuevo producto: {}", producto.getNombre());
        Producto nuevoProducto = productoService.guardar(producto);
        log.info("Producto creado exitosamente con ID: {}", nuevoProducto.getIdProducto());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> actualizar(@PathVariable Integer id, @Valid @RequestBody Producto producto) {
        log.info("Recibiendo solicitud para actualizar el producto con ID: {}", id);
        return productoService.actualizar(id, producto)
                .map(actualizado -> {
                    log.info("Producto con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Producto con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el producto con ID: {}", id);
        if (productoService.eliminar(id)) {
            log.info("Producto con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Producto con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }
}