package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.UpdatePasswordDTO;
import cl.duoc.msusuarios.dtos.UsuarioInputDTO;
import cl.duoc.msusuarios.dtos.UsuarioResponseDTO;
import cl.duoc.msusuarios.dtos.UsuarioUpdateDTO;
import cl.duoc.msusuarios.services.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioRestController {

    private final UsuarioService usuarioService;

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        log.info("Recibida petición para listar todos los usuarios");
        return ResponseEntity.ok(usuarioService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtenerPorId(@PathVariable Integer id) {
        log.info("Recibida petición para obtener usuario con ID: {}", id);
        return usuarioService.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    log.warn("Usuario con ID {} no encontrado", id);
                    return ResponseEntity.notFound().build();
                });
    }

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioInputDTO usuarioInputDTO) {
        log.info("Recibida petición para crear nuevo usuario con RUN: {}", usuarioInputDTO.getRun());
        UsuarioResponseDTO nuevoUsuario = usuarioService.guardar(usuarioInputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }
    //TODO: verificar que método put no revalide pre existencia de run y correo.
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioUpdateDTO usuarioUpdateDTO) {
        log.info("Recibida petición para actualizar datos del usuario ID: {}", id);
        return usuarioService.actualizar(id, usuarioUpdateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/password-update")
    public ResponseEntity<Void> actualizarPassword(
            @PathVariable Integer id,
            @Valid @RequestBody UpdatePasswordDTO updatePasswordDTO) {
        log.info("Recibida petición para cambiar contraseña de usuario ID: {}", id);
        usuarioService.actualizarPassword(id, updatePasswordDTO);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/verificar-correo")
    public ResponseEntity<Boolean> verificarCorreo(@RequestParam String correo) {
        log.info("Verificando disponibilidad del correo: {}", correo);
        boolean existe = usuarioService.existsByCorreo(correo);
        return ResponseEntity.ok(existe);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        log.info("Recibida petición para eliminar usuario con ID: {}", id);
        if (usuarioService.eliminar(id)) {
            log.info("Usuario con ID {} eliminado exitosamente", id);
            return ResponseEntity.noContent().build();
        }
        log.warn("No se pudo eliminar. Usuario con ID {} no encontrado", id);
        return ResponseEntity.notFound().build();
    }
}