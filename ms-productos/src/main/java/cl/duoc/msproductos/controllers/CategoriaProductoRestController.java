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
        log.info("Petición recibida para listar todas las categorías");
        return ResponseEntity.ok(categoriaProductoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaProductoResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Petición recibida para consultar categoría con ID: {}", id);
        return categoriaProductoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Categoría con ID: {} no encontrada", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<CategoriaProductoResponseDTO> crear(@Valid @RequestBody CategoriaProductoInputDTO inputDTO) {
        log.info("Petición recibida para crear una nueva categoría");
        CategoriaProductoResponseDTO nuevaCategoria = categoriaProductoService.guardar(inputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaProductoResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaProductoUpdateDTO updateDTO) {
        log.info("Petición recibida para actualizar categoría con ID: {}", id);
        return categoriaProductoService.actualizar(id, updateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Actualización fallida: Categoría con ID: {} no encontrada", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Petición recibida para eliminar categoría con ID: {}", id);
        if (categoriaProductoService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}