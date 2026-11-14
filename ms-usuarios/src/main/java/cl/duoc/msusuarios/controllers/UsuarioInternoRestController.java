package cl.duoc.msusuarios.controllers;

import cl.duoc.msusuarios.dtos.LoginRequestDTO;
import cl.duoc.msusuarios.dtos.UsuarioResponseDTO;
import cl.duoc.msusuarios.services.UsuarioService;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/usuarios/internos")
@RequiredArgsConstructor
@Hidden // Oculto en Swagger por ser de uso interno entre microservicios
public class UsuarioInternoRestController {

    private final UsuarioService usuarioService;

    @PostMapping("/validar")
    public ResponseEntity<UsuarioResponseDTO> validarCredenciales(@Valid @RequestBody LoginRequestDTO loginDto) {
        String correoOfuscado = ofuscarCorreo(loginDto.getCorreo());
        log.info("Petición interna recibida para validar credenciales del usuario: {}", correoOfuscado);

        return usuarioService.autenticarUsuario(loginDto)
                .map(usuario -> {
                    log.info("Credenciales validadas correctamente para usuario ID: {}", usuario.getIdUsuario());
                    return ResponseEntity.ok(usuario);
                })
                .orElseGet(() -> {
                    log.warn("Intento de validación fallido para el usuario: {}", correoOfuscado);
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
                });
    }

    /**
     * Utilidad privada para ofuscar el correo en los logs
     */
    private String ofuscarCorreo(String correo) {
        if (correo == null || !correo.contains("@")) {
            return "***";
        }
        try {
            String[] partes = correo.split("@");
            String nombre = partes[0];
            String dominio = partes[1];

            String nombreOfuscado = nombre.length() > 2
                    ? nombre.substring(0, 2) + "***"
                    : "***";

            return nombreOfuscado + "@" + dominio;
        } catch (Exception e) {
            log.warn("Error al intentar ofuscar el correo en el controlador interno");
            return "***@***";
        }
    }
}