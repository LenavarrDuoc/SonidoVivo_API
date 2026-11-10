package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.*;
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

    //Méto.do verificado.
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listarTodos() {
        log.info("Recibida petición para listar todos los usuarios");
        return ResponseEntity.ok(usuarioService.obtenerTodos());
    }

    //Méto.do verificado.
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

    //Méto.do verificado.
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioInputDTO usuarioInputDTO) {
        log.info("Recibida petición para crear nuevo usuario con RUN: {}", usuarioInputDTO.getRun());
        UsuarioResponseDTO nuevoUsuario = usuarioService.guardar(usuarioInputDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);

    }

    //Méto.do verificado.
    @PostMapping("/check-email")
    public ResponseEntity<Boolean> verificarCorreo(@Valid @RequestBody ValidacionCorreoDTO dto) {
        log.info("Recibida petición para verificar un correo de usuario");
        return ResponseEntity.ok(usuarioService.existsByCorreo(dto.correo()));
        //Se recibe correo por body a través de un JSON y se recibe con un DTO para no exponer datos sensibles en query URL ni en logs.

    }

    //Méto.do verificado.
    @PutMapping("/{id}")//Méto.do verificado.
    public ResponseEntity<UsuarioResponseDTO> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioUpdateDTO usuarioUpdateDTO) {
        log.info("Recibida petición para actualizar datos del usuario ID: {}", id);
        return usuarioService.actualizar(id, usuarioUpdateDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());

    }

    //Méto.do verificado.
    @PatchMapping("/{id}/password-update")
    public ResponseEntity<Void> actualizarPassword(
            @PathVariable Integer id,
            @Valid @RequestBody UpdatePasswordDTO updatePasswordDTO) {
        log.info("Recibida petición para cambiar contraseña de usuario ID: {}", id);
        usuarioService.actualizarPassword(id, updatePasswordDTO);
        return ResponseEntity.noContent().build();
    }

    //Méto.do verificado.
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