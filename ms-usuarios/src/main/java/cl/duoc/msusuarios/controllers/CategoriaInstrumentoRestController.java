package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.services.CategoriaInstrumentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/categorias-instrumentos")
@RequiredArgsConstructor
public class CategoriaInstrumentoRestController {

    private final CategoriaInstrumentoService categoriaInstrumentoService;

    // Este endpoint debe ser consumido por el FrontEnd al cargar la lista de categorías de instrumentos en "Formulario de Registro".
    @GetMapping
    public ResponseEntity<List<CategoriaInstrumento>> listarTodos() {
        log.info("Recibiendo solicitud para listar todas las categorías de instrumentos.");
        List<CategoriaInstrumento> categorias = categoriaInstrumentoService.obtenerTodos();
        log.info("Se encontraron {} categorías de instrumentos.", categorias.size());
        return ResponseEntity.ok(categorias);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaInstrumento> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener la categoría de instrumento con ID: {}", id);
        return categoriaInstrumentoService.obtenerPorId(id)
                .map(categoria -> {
                    log.info("Categoría de instrumento con ID: {} encontrada exitosamente.", id);
                    return ResponseEntity.ok(categoria);
                })
                .orElseGet(() -> {
                    log.warn("Categoría de instrumento con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<CategoriaInstrumento> crear(@Valid @RequestBody CategoriaInstrumento categoria) {
        log.info("Recibiendo solicitud para crear una nueva categoría de instrumento: {}", categoria.getNombreCategoriaInst());
        CategoriaInstrumento nuevaCategoria = categoriaInstrumentoService.guardar(categoria);
        log.info("Categoría de instrumento creada exitosamente con ID: {}", nuevaCategoria.getIdCategoriaInst());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaInstrumento> actualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaInstrumento categoria) {
        log.info("Recibiendo solicitud para actualizar la categoría de instrumento con ID: {}", id);
        return categoriaInstrumentoService.actualizar(id, categoria)
                .map(actualizada -> {
                    log.info("Categoría de instrumento con ID: {} actualizada exitosamente.", id);
                    return ResponseEntity.ok(actualizada);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Categoría de instrumento con ID: {} no encontrada.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar la categoría de instrumento con ID: {}", id);
        if (categoriaInstrumentoService.eliminar(id)) {
            log.info("Categoría de instrumento con ID: {} eliminada exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Categoría de instrumento con ID: {} no encontrada.", id);
        return ResponseEntity.notFound().build();
    }
}