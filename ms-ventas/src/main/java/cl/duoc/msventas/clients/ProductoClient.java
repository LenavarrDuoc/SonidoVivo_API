package cl.duoc.msventas.clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import cl.duoc.msventas.dto.ProductoResponseDTO;
import cl.duoc.msventas.dto.ProductoStockUpdateDTO;


@FeignClient(name = "ms-productos", url = "${application.clients.productos-url:http://ms-productos:8080}")
public interface ProductoClient {
    @GetMapping("/api/v1/productos/{id}")
    ProductoResponseDTO obtenerPorId(@PathVariable("id") Integer id);

    @PatchMapping("/api/v1/productos/{id}/stock")
    ProductoResponseDTO ajustarStock(@PathVariable("id") Integer id, @RequestBody ProductoStockUpdateDTO dto);
}