package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.models.EstiloMusical;
import cl.duoc.msusuarios.services.EstiloMusicalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/estilos-musicales")
@RequiredArgsConstructor
public class EstiloMusicalRestController {

    private final EstiloMusicalService estiloMusicalService;

    //Este endpoint debe ser consumido por el ForntEnd al cargar la lista de estilos musicales en "Formulario de Registro".
    @GetMapping
    public ResponseEntity<List<EstiloMusical>> listarTodos() {
        return ResponseEntity.ok(estiloMusicalService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstiloMusical> obtenerPorId(@PathVariable Integer id) {
        return estiloMusicalService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EstiloMusical> crear(@RequestBody EstiloMusical estilo) {
        EstiloMusical nuevoEstilo = estiloMusicalService.guardar(estilo);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEstilo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstiloMusical> actualizar(@PathVariable Integer id, @RequestBody EstiloMusical estilo) {
        return estiloMusicalService.actualizar(id, estilo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        if (estiloMusicalService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}