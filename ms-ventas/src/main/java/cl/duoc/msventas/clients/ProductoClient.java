package cl.duoc.msventas.clients;

import cl.duoc.msventas.dto.ProductoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@FeignClient(name = "ms-productos", url = "localhost:8082/api/v1/productos")
public interface ProductoClient {
    @GetMapping("/{id}")
    ProductoDTO obtenerPorId(@PathVariable("id") Integer id);
}