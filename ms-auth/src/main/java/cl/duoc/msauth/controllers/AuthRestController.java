package cl.duoc.msauth.controllers;

import cl.duoc.msauth.dtos.AuthResponseDTO;
import cl.duoc.msauth.dtos.LoginRequestDTO;
import cl.duoc.msauth.mappers.AuthMapper;
import cl.duoc.msauth.services.AuthService;
import cl.duoc.msauth.services.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final AuthService authService;
    private final AuthMapper authMapper;
    private final JwtService jwtService;

    @PostMapping("/login")
    @Operation(summary = "Autenticar y obtener JWT", description = "Valida credenciales en ms-usuarios y genera un token")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {

        // Usamos getCorreo() según tu LoginRequestDTO
        String correoOfuscado = authMapper.ofuscarCorreo(request.getCorreo());
        log.info("Petición REST recibida en /login para: {}", correoOfuscado);

        AuthResponseDTO response = authService.login(request);

        log.info("Petición REST procesada con éxito para: {}", correoOfuscado);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/validate")
    public ResponseEntity<Void> validarToken(@RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader) {

        // 1. Verificamos que venga el header Authorization con el prefijo "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // 2. Extraemos el token quitando "Bearer " (los primeros 7 caracteres)
        String token = authHeader.substring(7);

        // 3. Validamos firma y expiración
        if (!jwtService.isTokenValido(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build(); // 401: Traefik bloqueará el paso
        }

        // 4. Si es válido, extraemos los datos
        String correo = jwtService.extraerCorreo(token);
        String rol = jwtService.extraerRol(token);

        // 5. Inyectamos los datos en los Headers de respuesta
        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("X-Usuario-Correo", correo);
        responseHeaders.add("X-Usuario-Rol", rol);

        // 6. Retornamos 200 OK con los headers.
        // Traefik tomará estos headers y se los inyectará a la petición original hacia Productos/Carrito/Ventas.
        return ResponseEntity.ok().headers(responseHeaders).build();
    }
}