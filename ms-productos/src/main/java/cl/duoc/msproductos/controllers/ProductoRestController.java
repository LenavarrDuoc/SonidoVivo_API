package cl.duoc.msproductos.controllers;

import cl.duoc.msproductos.dto.ProductoInputDTO;
import cl.duoc.msproductos.dto.ProductoResponseDTO;
import cl.duoc.msproductos.dto.ProductoUpdateDTO;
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
    public ResponseEntity<List<ProductoResponseDTO>> listarTodos() {
        log.info("Procesando solicitud para listar todos los productos");
        return ResponseEntity.ok(productoService.obtenerTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ProductoResponseDTO>> listarActivos() {
        log.info("Procesando solicitud para listar productos activos");
        return ResponseEntity.ok(productoService.obtenerActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Procesando solicitud para consultar producto con ID: {}", id);
        ProductoResponseDTO productoResponseDTO = productoService.obtenerPorId(id);
        return ResponseEntity.ok(productoResponseDTO);
    }

    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoInputDTO inputDTO) {
        // Registramos solo metadatos inofensivos (como la categoría) para trazabilidad, nunca nombres, descripciones o datos sensibles.
        log.info("Iniciando creación de nuevo producto (Categoría ID: {})", inputDTO.getIdCategoriaProducto());

        ProductoResponseDTO nuevoProducto = productoService.guardar(inputDTO);

        log.info("Producto creado exitosamente con ID asignado: {}", nuevoProducto.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoProducto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody ProductoUpdateDTO updateDTO) {
        log.info("Iniciando actualización de producto con ID: {}", id);

        return productoService.actualizar(id, updateDTO)
                .map(productoActualizado -> {
                    log.info("Producto con ID: {} actualizado exitosamente", id);
                    return ResponseEntity.ok(productoActualizado);
                })
                .orElseGet(() -> {
                    log.warn("Actualización fallida: No se encontró el producto con ID: {}", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Iniciando eliminación de producto con ID: {}", id);

        if (productoService.eliminar(id)) {
            log.info("Producto con ID: {} eliminado exitosamente", id);
            return ResponseEntity.noContent().build();
        }

        log.warn("Eliminación fallida: No se encontró el producto con ID: {}", id);
        return ResponseEntity.notFound().build();
    }
}