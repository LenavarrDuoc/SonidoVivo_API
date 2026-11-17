package cl.duoc.msauth.services;

import cl.duoc.msauth.clients.UsuarioFeignClient;
import cl.duoc.msauth.dtos.AuthResponseDTO;
import cl.duoc.msauth.dtos.LoginRequestDTO;
import cl.duoc.msauth.dtos.UsuarioResponseDTO;
import cl.duoc.msauth.mappers.AuthMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioFeignClient usuarioFeignClient;
    private final AuthMapper authMapper;
    private final JwtService jwtService; // Inyectado correctamente para generar el JWT

    public AuthResponseDTO login(LoginRequestDTO request) {
        // Usamos getCorreo() según tu LoginRequestDTO y el méto.do ofuscarCorreo del mapper
        String correoOfuscado = authMapper.ofuscarCorreo(request.getCorreo());
        log.info("Iniciando proceso de autenticación para el usuario: {}", correoOfuscado);

        try {
            // 1. Validar contra ms-usuarios
            UsuarioResponseDTO usuario = usuarioFeignClient.validarCredenciales(request);
            log.info("Credenciales correctas para: {}. Procediendo a generar token.", correoOfuscado);

            // 2. Generar Token real delegado a JwtService
            String token = jwtService.generarToken(usuario);

            log.info("Token generado exitosamente para el usuario: {}", correoOfuscado);

            // 3. Mapear y retornar
            return authMapper.toAuthResponseDTO(token);

        } catch (Exception e) {
            log.error("Fallo la autenticación para el usuario: {}. Causa: {}", correoOfuscado, e.getMessage());
            throw new RuntimeException("Credenciales inválidas o error de comunicación");
        }
    }
}