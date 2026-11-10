package cl.duoc.msproductos.controllers;

import cl.duoc.msproductos.dto.CategoriaProductoInputDTO;
import cl.duoc.msproductos.dto.CategoriaProductoResponseDTO;
import cl.duoc.msproductos.dto.CategoriaProductoUpdateDTO;
import cl.duoc.msproductos.services.CategoriaProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/categorias-productos")
@RequiredArgsConstructor
public class CategoriaProductoRestController {

    private final CategoriaProductoService categoriaProductoService;

    @GetMapping
    public ResponseEntity<List<CategoriaProductoResponseDTO>> listarTodos() {
        log.info("Recibiendo solicitud para listar todas las categorías de productos.");
        List<CategoriaProductoResponseDTO> categorias = categoriaProductoService.obtenerTodos();
        log.info("Se encontraron {} categorías de productos.", categorias.size());
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaProductoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Petición recibida para consultar categoría con ID: {}", id);
        return categoriaProductoService.obtenerPorId(id)
                .map(categoria -> {
                    log.info("Categoría de producto con ID: {} encontrada exitosamente.", id);
                    return ResponseEntity.ok(categoria);
                })
                .orElseGet(() -> {
                    log.warn("Categoría de producto con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<CategoriaProductoResponseDTO> crear(@Valid @RequestBody CategoriaProductoInputDTO inputDTO) {
        log.info("Petición recibida para crear una nueva categoría");
        CategoriaProductoResponseDTO nuevaCategoria = categoriaProductoService.guardar(inputDTO);
        log.info("Categoría de producto creada exitosamente con ID: {}", nuevaCategoria.getIdCategoriaProd());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaProductoResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaProductoUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud para actualizar la categoría de producto con ID: {}", id);
        return categoriaProductoService.actualizar(id, updateDTO)
                .map(actualizada -> {
                    log.info("Categoría de producto con ID: {} actualizada exitosamente.", id);
                    return ResponseEntity.ok(actualizada);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Categoría de producto con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar la categoría de producto con ID: {}", id);
        if (categoriaProductoService.eliminar(id)) {
            log.info("Categoría de producto con ID: {} eliminada exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Categoría de producto con ID: {} no encontrada.", id);
        return ResponseEntity.notFound().build();
    }
}