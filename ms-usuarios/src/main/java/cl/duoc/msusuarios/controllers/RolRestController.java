package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.models.Rol;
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

    // Este endpoint debe ser consumido por el FrontEnd al cargar la lista de roles de usuario en "Pantalla Administrador".
    @GetMapping
    public ResponseEntity<List<Rol>> listarTodos() {
        log.info("Recibiendo solicitud para listar todos los roles.");
        List<Rol> roles = rolService.obtenerTodos();
        log.info("Se encontraron {} roles.", roles.size());
        return ResponseEntity.ok(roles);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rol> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para obtener el rol con ID: {}", id);
        return rolService.obtenerPorId(id)
                .map(rol -> {
                    log.info("Rol con ID: {} encontrado exitosamente.", id);
                    return ResponseEntity.ok(rol);
                })
                .orElseGet(() -> {
                    log.warn("Rol con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<Rol> crear(@Valid @RequestBody Rol rol) {
        log.info("Recibiendo solicitud para crear un nuevo rol: {}", rol.getNombreRol());
        Rol nuevoRol = rolService.guardar(rol);
        log.info("Rol creado exitosamente con ID: {}", nuevoRol.getIdRol());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoRol);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rol> actualizar(@PathVariable Integer id, @Valid @RequestBody Rol rol) {
        log.info("Recibiendo solicitud para actualizar el rol con ID: {}", id);
        return rolService.actualizar(id, rol)
                .map(actualizado -> {
                    log.info("Rol con ID: {} actualizado exitosamente.", id);
                    return ResponseEntity.ok(actualizado);
                })
                .orElseGet(() -> {
                    log.warn("No se pudo actualizar. Rol con ID: {} no encontrado.", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibiendo solicitud para eliminar el rol con ID: {}", id);
        if (rolService.eliminar(id)) {
            log.info("Rol con ID: {} eliminado exitosamente.", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Rol con ID: {} no encontrado.", id);
        return ResponseEntity.notFound().build();
    }
}