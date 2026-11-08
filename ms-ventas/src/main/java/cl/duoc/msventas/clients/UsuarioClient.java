package cl.duoc.msventas.clients;

import cl.duoc.msventas.dto.UsuarioDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Asumiendo que ms-usuarios corre en el puerto 8081
@FeignClient(name = "ms-usuarios", url = "localhost:8081/api/v1/usuarios")
public interface UsuarioClient {
    @GetMapping("/{id}")
    UsuarioDTO obtenerPorId(@PathVariable("id") Integer id);
}