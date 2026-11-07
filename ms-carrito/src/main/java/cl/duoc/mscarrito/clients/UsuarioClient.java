package cl.duoc.mscarrito.clients;

import cl.duoc.mscarrito.dto.UsuarioDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-usuarios", url = "${application.clients.usuarios-url:http://localhost:8081}")
public interface UsuarioClient {

    @GetMapping("/api/v1/usuarios/{id}")
    UsuarioDTO obtenerUsuarioPorId(@PathVariable("id") Integer id);
}
