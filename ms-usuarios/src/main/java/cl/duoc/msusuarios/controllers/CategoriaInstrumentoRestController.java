package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.models.CategoriaInstrumento;
import cl.duoc.msusuarios.services.CategoriaInstrumentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categorias-instrumentos")
@RequiredArgsConstructor
public class CategoriaInstrumentoRestController {

    private final CategoriaInstrumentoService categoriaInstrumentoService;

    //Este endpoint debe ser consumido por el ForntEnd al cargar la lista de categorías de instrumentos en "Formulario de Registro".
    @GetMapping
    public ResponseEntity<List<CategoriaInstrumento>> listarTodos() {
        return ResponseEntity.ok(categoriaInstrumentoService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoriaInstrumento> obtenerPorId(@PathVariable Integer id) {
        return categoriaInstrumentoService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CategoriaInstrumento> crear(@RequestBody CategoriaInstrumento categoria) {
        CategoriaInstrumento nuevaCategoria = categoriaInstrumentoService.guardar(categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCategoria);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoriaInstrumento> actualizar(@PathVariable Integer id, @RequestBody CategoriaInstrumento categoria) {
        return categoriaInstrumentoService.actualizar(id, categoria)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (categoriaInstrumentoService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}