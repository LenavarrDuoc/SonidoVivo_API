package cl.duoc.mscarrito.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import cl.duoc.mscarrito.dto.UsuarioResponseDTO;

// SOLUCIÓN: Cambiar localhost por ms-usuarios
@FeignClient(name = "ms-usuarios", url = "${application.clients.usuarios-url:http://ms-usuarios:8080}")
public interface UsuarioClient {

    @GetMapping("/api/v1/usuarios/{id}")
    UsuarioResponseDTO obtenerPorId(@PathVariable("id") Integer id);
}