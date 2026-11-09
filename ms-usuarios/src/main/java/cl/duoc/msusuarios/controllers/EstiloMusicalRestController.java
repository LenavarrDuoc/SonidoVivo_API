package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.EstiloMusicalInputDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalResponseDTO;
import cl.duoc.msusuarios.dtos.EstiloMusicalUpdateDTO;
import cl.duoc.msusuarios.services.EstiloMusicalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/estilos-musicales")
@RequiredArgsConstructor
public class EstiloMusicalRestController {

    private final EstiloMusicalService estiloMusicalService;

    @GetMapping
    public ResponseEntity<List<EstiloMusicalResponseDTO>> listarTodos() {
        log.info("Petición REST recibida para listar todos los estilos musicales");
        return ResponseEntity.ok(estiloMusicalService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstiloMusicalResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Petición REST recibida para consultar estilo musical con ID: {}", id);
        return estiloMusicalService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Consulta fallida: Estilo musical con ID: {} no encontrado", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<EstiloMusicalResponseDTO> crear(@Valid @RequestBody EstiloMusicalInputDTO inputDTO) {
        log.info("Petición REST recibida para crear un nuevo estilo musical");
        EstiloMusicalResponseDTO nuevoEstilo = estiloMusicalService.guardar(inputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEstilo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstiloMusicalResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody EstiloMusicalUpdateDTO updateDTO) {
        log.info("Petición REST recibida para actualizar estilo musical con ID: {}", id);
        return estiloMusicalService.actualizar(id, updateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Actualización fallida: Estilo musical con ID: {} no encontrado", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Petición REST recibida para eliminar estilo musical con ID: {}", id);
        if (estiloMusicalService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}