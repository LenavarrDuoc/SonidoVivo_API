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

    // Este endpoint debe ser consumido por el FrontEnd al cargar la lista de estilos musicales en "Formulario de Registro".
    @GetMapping
    public ResponseEntity<List<EstiloMusicalResponseDTO>> listarTodos() {
        log.info("Petición REST recibida para listar todos los estilos musicales");
        List<EstiloMusicalResponseDTO> estilos = estiloMusicalService.obtenerTodos();
        log.info("Se encontraron {} estilos musicales.", estilos.size());
        return ResponseEntity.ok(estilos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstiloMusicalResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Petición REST recibida para consultar estilo musical con ID: {}", id);
        return estiloMusicalService.obtenerPorId(id)
                .map(estilo -> {
                    log.info("Estilo musical con ID: {} encontrado exitosamente.", id);
                    return ResponseEntity.ok(estilo);
                })
                .orElseGet(() -> {
                    log.warn("Estilo musical con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<EstiloMusicalResponseDTO> crear(@Valid @RequestBody EstiloMusicalInputDTO inputDTO) {
        log.info("Petición REST recibida para crear un nuevo estilo musical");
        EstiloMusicalResponseDTO nuevoEstilo = estiloMusicalService.guardar(inputDTO);
        log.info("Estilo musical creado exitosamente con ID: {}", nuevoEstilo.getIdEstilo());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoEstilo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EstiloMusicalResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody EstiloMusicalUpdateDTO updateDTO) {
        log.info("Recibiendo solicitud para actualizar el estilo musical con ID: {}", id);
        return estiloMusicalService.actualizar(id, updateDTO)
                .map(actualizado -> {
                    log.info("Estilo musical con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Estilo musical con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el estilo musical con ID: {}", id);
        if (estiloMusicalService.eliminar(id)) {
            log.info("Estilo musical con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Estilo musical con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }
}