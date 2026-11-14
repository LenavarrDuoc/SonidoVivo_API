package cl.duoc.msauth.clients;

import cl.duoc.msauth.dtos.LoginRequestDTO;
import cl.duoc.msauth.dtos.UsuarioResponseDTO; // DTO espejo del que tienes en ms-usuarios
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "ms-usuarios", url = "${application.clients.usuarios-url:http://ms-usuarios:8080}")
public interface UsuarioFeignClient {

    // Este endpoint debe existir en ms-usuarios para validar la contraseña con BCrypt
    @PostMapping("/api/v1/usuarios/internos/validar")
    UsuarioResponseDTO validarCredenciales(@RequestBody LoginRequestDTO loginRequest);
}