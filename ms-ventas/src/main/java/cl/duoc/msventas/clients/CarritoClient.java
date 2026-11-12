package cl.duoc.msventas.clients;

import cl.duoc.msventas.dto.CarritoResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// Se conecta directamente al contenedor ms-carrito por el puerto 8080
@FeignClient(name = "ms-carrito", url = "${application.clients.carrito-url:http://ms-carrito:8080}")
public interface CarritoClient {

    @GetMapping("/api/v1/carritos/usuario/{idUsuario}")
    CarritoResponseDTO obtenerCarritoPorUsuario(@PathVariable("idUsuario") Integer idUsuario);

    @DeleteMapping("/api/v1/carritos/usuario/{idUsuario}/vaciar")
    void vaciarCarrito(@PathVariable("idUsuario") Integer idUsuario);
}