package cl.duoc.mscarrito.clients;

import cl.duoc.mscarrito.dto.ProductoResponseDTO;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "ms-productos", url = "${application.clients.productos-url:http://ms-productos:8080}")
public interface ProductoClient {
    @GetMapping("/api/v1/productos/{id}")
    ProductoResponseDTO obtenerPorId(@PathVariable("id") Integer id);
}
