package cl.duoc.msventas.clients;

import cl.duoc.msventas.dto.UsuarioResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Asumiendo que ms-usuarios corre en el puerto 8081
@FeignClient(name = "ms-usuarios", url = "${application.clients.usuarios-url:http://ms-usuarios:8080}")
public interface UsuarioClient {

    @GetMapping("/api/v1/usuarios/{id}")
    UsuarioResponseDTO obtenerPorId(@PathVariable("id") Integer id);
}
