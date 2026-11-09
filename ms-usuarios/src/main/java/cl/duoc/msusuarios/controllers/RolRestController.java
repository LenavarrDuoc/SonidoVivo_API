package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.RolInputDTO;
import cl.duoc.msusuarios.dtos.RolResponseDTO;
import cl.duoc.msusuarios.dtos.RolUpdateDTO;
import cl.duoc.msusuarios.services.RolService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RolRestController {

    private final RolService rolService;

    @GetMapping
    public ResponseEntity<List<RolResponseDTO>> listarTodos() {
        log.info("Petición REST recibida para listar todos los roles");
        return ResponseEntity.ok(rolService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RolResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Petición REST recibida para consultar rol con ID: {}", id);
        return rolService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Consulta fallida: Rol con ID: {} no encontrado", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<RolResponseDTO> crear(@Valid @RequestBody RolInputDTO inputDTO) {
        log.info("Petición REST recibida para crear un nuevo rol");
        RolResponseDTO nuevoRol = rolService.guardar(inputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoRol);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RolResponseDTO> actualizar(@PathVariable Integer id, @Valid @RequestBody RolUpdateDTO updateDTO) {
        log.info("Petición REST recibida para actualizar rol con ID: {}", id);
        return rolService.actualizar(id, updateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Actualización fallida: Rol con ID: {} no encontrado", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Petición REST recibida para eliminar rol con ID: {}", id);
        if (rolService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}